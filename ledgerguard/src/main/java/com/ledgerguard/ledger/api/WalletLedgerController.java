package com.ledgerguard.ledger.api;

import com.ledgerguard.ledger.api.LedgerApiDtos.*;
import com.ledgerguard.ledger.entity.LedgerTransaction;
import com.ledgerguard.ledger.entity.TransactionStatus;
import com.ledgerguard.ledger.entity.Wallet;
import com.ledgerguard.ledger.posting.LedgerPostingService;
import com.ledgerguard.ledger.posting.PostingCommand;
import com.ledgerguard.ledger.posting.PostingResult;
import com.ledgerguard.ledger.posting.WalletNotFoundException;
import com.ledgerguard.ledger.repository.LedgerTransactionRepository;
import com.ledgerguard.ledger.repository.WalletLedgerEntryRepository;
import com.ledgerguard.ledger.repository.WalletRepository;
import com.ledgerguard.ledger.state.TransactionStateService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class WalletLedgerController {

    private final WalletRepository walletRepository;
    private final LedgerTransactionRepository transactionRepository;
    private final WalletLedgerEntryRepository entryRepository;
    private final TransactionStateService stateService;
    private final LedgerPostingService postingService;

    public WalletLedgerController(WalletRepository walletRepository,
                                  LedgerTransactionRepository transactionRepository,
                                  WalletLedgerEntryRepository entryRepository,
                                  TransactionStateService stateService,
                                  LedgerPostingService postingService) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.entryRepository = entryRepository;
        this.stateService = stateService;
        this.postingService = postingService;
    }

    @PostMapping("/wallets")
    public ResponseEntity<?> createWallet(@Valid @RequestBody CreateWalletRequest req) {
        if (walletRepository.existsById(req.walletId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "WALLET_ALREADY_EXISTS", "walletId", req.walletId()));
        }
        BigDecimal initial = req.initialBalance() != null ? req.initialBalance() : BigDecimal.ZERO;
        Wallet wallet = new Wallet(
                req.walletId().trim(),
                req.ownerId().trim(),
                req.currency().trim().toUpperCase(Locale.ROOT),
                initial,
                false
        );
        Wallet saved = walletRepository.saveAndFlush(wallet);
        return ResponseEntity.status(HttpStatus.CREATED).body(toWalletResponse(saved));
    }

    @GetMapping("/wallets/{walletId}")
    public ResponseEntity<?> getWalletStatement(@PathVariable String walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found: " + walletId));
        var entries = entryRepository.findTop50ByWalletIdOrderByCreatedAtDesc(walletId).stream()
                .map(e -> new LedgerEntryView(
                        e.getEntryId(),
                        e.getTransactionId(),
                        e.getDirection().name(),
                        e.getAmount(),
                        e.getBalanceAfter(),
                        e.getCreatedAt()
                ))
                .toList();
        return ResponseEntity.ok(new WalletStatementResponse(toWalletResponse(wallet), entries));
    }

    @PostMapping("/ledger/post")
    public ResponseEntity<?> postTransaction(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PostLedgerRequest req) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "MISSING_IDEMPOTENCY_KEY", "message", "Idempotency-Key header is required"));
        }
        String cleanKey = idempotencyKey.trim();
        String normalizedCurrency = req.currency().trim().toUpperCase(Locale.ROOT);
        String canonicalPayload = req.type().name() + "|" + req.walletId().trim() + "|"
                + req.amount().stripTrailingZeros().toPlainString() + "|" + normalizedCurrency;
        String requestHash = sha256(canonicalPayload);

        Optional<LedgerTransaction> existingOpt = transactionRepository.findByIdempotencyKey(cleanKey);
        if (existingOpt.isPresent()) {
            LedgerTransaction existing = existingOpt.get();
            if (existing.getRequestHash() != null && !existing.getRequestHash().equals(requestHash)) {
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                        .body(Map.of("error", "IDEMPOTENCY_PAYLOAD_MISMATCH", "idempotencyKey", cleanKey));
            }
            BigDecimal balanceAfter = walletRepository.findById(existing.getWalletId())
                    .map(Wallet::getBalance)
                    .orElse(BigDecimal.ZERO);
            return ResponseEntity.ok()
                    .header("X-Idempotent-Replay", "true")
                    .body(new PostLedgerResponse(
                            existing.getTransactionId(),
                            existing.getStatus(),
                            existing.getFailureReason(),
                            balanceAfter,
                            true
                    ));
        }
        String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
        try {
            LedgerTransaction pendingTx = new LedgerTransaction();
            pendingTx.setTransactionId(txId);
            pendingTx.setIdempotencyKey(cleanKey);
            pendingTx.setRequestHash(requestHash);
            pendingTx.setType(req.type());
            pendingTx.setWalletId(req.walletId().trim());
            pendingTx.setAmount(req.amount());
            pendingTx.setCurrency(normalizedCurrency);
            pendingTx.setStatus(TransactionStatus.PENDING);
            stateService.insertPending(pendingTx);
        } catch (DataIntegrityViolationException ex) {
            LedgerTransaction raceExisting = transactionRepository.findByIdempotencyKey(cleanKey).orElseThrow();
            if (raceExisting.getRequestHash() != null && !raceExisting.getRequestHash().equals(requestHash)) {
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                        .body(Map.of("error", "IDEMPOTENCY_PAYLOAD_MISMATCH", "idempotencyKey", cleanKey));
            }
            BigDecimal balanceAfter = walletRepository.findById(raceExisting.getWalletId())
                    .map(Wallet::getBalance)
                    .orElse(BigDecimal.ZERO);
            return ResponseEntity.ok()
                    .header("X-Idempotent-Replay", "true")
                    .body(new PostLedgerResponse(
                            raceExisting.getTransactionId(),
                            raceExisting.getStatus(),
                            raceExisting.getFailureReason(),
                            balanceAfter,
                            true
                    ));
        }

        PostingResult result = postingService.post(new PostingCommand(
                txId,
                req.type(),
                req.walletId().trim(),
                req.amount(),
                normalizedCurrency
        ));

        return ResponseEntity.ok(new PostLedgerResponse(
                txId,
                result.status(),
                result.failureCode(),
                result.balanceAfter(),
                false
        ));
    }

    private WalletResponse toWalletResponse(Wallet w) {
        return new WalletResponse(
                w.getId(),
                w.getOwnerId(),
                w.getCurrency(),
                w.getBalance(),
                w.isSystem(),
                w.getUpdatedAt()
        );
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to compute SHA-256", e);
        }
    }
}
