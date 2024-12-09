package com.egrand.sweetdata.database.service.dialect;

/**
 * PostgreSQL 方言
 *
 */
public class PostgreSQLDBDialect implements DBDialect {
	@Override
	public boolean match(String jdbcUrl) {
		return jdbcUrl.contains(":postgresql:") || jdbcUrl.contains(":greenplum:");
	}

	@Override
	public String getPageSql(String sql) {
		return sql + "\n limit ${LIMIT} offset ${OFFSET}";
	}
}
