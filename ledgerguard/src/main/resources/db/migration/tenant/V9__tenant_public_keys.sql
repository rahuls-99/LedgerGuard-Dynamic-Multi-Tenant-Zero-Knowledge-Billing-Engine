USE db_tenant_alpha;
DELETE FROM flyway_schema_history WHERE version = '9';

USE db_tenant_beta;
DELETE FROM flyway_schema_history WHERE version = '9';