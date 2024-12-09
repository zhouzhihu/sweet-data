package com.egrand.sweetdata.database.service.dialect;

/**
 * SQL Server 方言
 *
 */
public class SQLServerDBDialect implements DBDialect {
	@Override
	public boolean match(String jdbcUrl) {
		return jdbcUrl.contains(":sqlserver2012:");
	}

	@Override
	public String getPageSql(String sql) {
		return sql + "\n OFFSET ${OFFSET} ROWS FETCH NEXT ${LIMIT} ROWS ONLY";
	}
}
