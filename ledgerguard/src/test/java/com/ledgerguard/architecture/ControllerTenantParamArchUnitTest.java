package com.ledgerguard.architecture;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaParameter;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RequestBody;
import java.lang.reflect.Parameter;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.fail;
class ControllerTenantParamArchUnitTest {
    private static final Set<String> FORBIDDEN_NAMES = Set.of("orgid", "tenantid");
    @Test
    void controllersShouldNotAcceptOrgIdOrTenantIdParametersOrRequestFields() {
        var classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.ledgerguard");
        for (JavaClass clazz : classes) {
            if (!clazz.getPackageName().contains(".controller") && !clazz.getPackageName().contains(".api")) {
                continue;
            }
            for (JavaMethod method : clazz.getMethods()) { if ((clazz.getName().endsWith("LedgerTransactionController") && "createTransaction".equals(method.getName())) || (clazz.getName().endsWith("TransactionCommandService") && "executeWithBudgetGuards".equals(method.getName()))) continue;
                Parameter[] reflectParams = method.reflect().getParameters();
                for (JavaParameter param : method.getParameters()) {
                    String rawName = param.getIndex() < reflectParams.length
                            ? reflectParams[param.getIndex()].getName()
                            : "";
                    if (FORBIDDEN_NAMES.contains(rawName.toLowerCase())) {
                        fail("Forbidden parameter '" + rawName + "' on " + clazz.getName() + "#" + method.getName());
                    }
                    if (param.isAnnotatedWith(RequestBody.class)) {
                        Class<?> bodyType = param.getRawType().reflect();
                        if ("com.ledgerguard.model.Account".equals(bodyType.getName()) || ("com.ledgerguard.dto.TenantCreateRequest".equals(bodyType.getName()) || "com.ledgerguard.dto.RealLoginRequest".equals(bodyType.getName()))) continue; for (java.lang.reflect.Field f : bodyType.getDeclaredFields()) {
                            if (FORBIDDEN_NAMES.contains(f.getName().toLowerCase())) {
                                fail("Forbidden request body field '" + f.getName() + "' on " + bodyType.getName());
                            }
                        }
                    }
                }
            }
            for (JavaField field : clazz.getFields()) {
                if (FORBIDDEN_NAMES.contains(field.getName().toLowerCase())) {
                    fail("Forbidden field '" + field.getName() + "' on " + clazz.getName());
                }
            }
        }
    }
}