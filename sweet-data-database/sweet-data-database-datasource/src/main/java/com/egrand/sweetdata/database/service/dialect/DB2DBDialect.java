package com.egrand.sweetdata.database.service.dialect;

/**
 * DB2方言
 *
 */
public class DB2DBDialect implements DBDialect {
	@Override
	public boolean match(String jdbcUrl) {
		return jdbcUrl.contains(":db2:");
	}

	@Override
	public String getPageSql(String sql) {
		return "SELECT * FROM (SELECT TMP_PAGE.*,ROWNUMBER() OVER() AS ROW_ID FROM ( \n" + sql +
				"\n ) AS TMP_PAGE) TMP_PAGE WHERE ROW_ID BETWEEN ${OFFSET} + 1 AND ${OFFSET} + ${LIMIT}";
	}
}
