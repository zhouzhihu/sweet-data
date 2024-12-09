package com.egrand.sweetdata.database.service.dialect;

/**
 * 人大金仓kingbase方言
 *
 * @author is_lixy@163.com
 */
public class KingbaseSQLDBDialect implements DBDialect {

	@Override
	public boolean match(String jdbcUrl) {
		return jdbcUrl.contains(":kingbase8:");
	}

	@Override
	public String getPageSql(String sql) {
		return sql + "\n limit ${LIMIT} offset ${OFFSET}";
	}
}
