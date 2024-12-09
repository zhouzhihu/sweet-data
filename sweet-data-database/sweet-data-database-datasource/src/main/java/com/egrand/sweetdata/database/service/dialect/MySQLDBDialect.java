package com.egrand.sweetdata.database.service.dialect;


/**
 * mysql 方言
 *
 */
public class MySQLDBDialect implements DBDialect {

	@Override
	public boolean match(String jdbcUrl) {
		return jdbcUrl.contains(":mysql:") || jdbcUrl.contains(":mariadb:") || jdbcUrl.contains(":cobar:");
	}

	@Override
	public String getPageSql(String sql) {
		return sql + "\n limit ${OFFSET}, ${LIMIT}";
	}

	@Override
	public String escapeUnderline() {
		return "ESCAPE '/'";
	}
}
