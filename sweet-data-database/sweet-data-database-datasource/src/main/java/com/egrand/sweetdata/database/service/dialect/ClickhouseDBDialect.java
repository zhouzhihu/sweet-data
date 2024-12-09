package com.egrand.sweetdata.database.service.dialect;

/**
 * ClickHouse方言
 *
 */
public class ClickhouseDBDialect extends MySQLDBDialect {

	@Override
	public boolean match(String jdbcUrl) {
		return jdbcUrl.contains(":clickhouse:");
	}
}
