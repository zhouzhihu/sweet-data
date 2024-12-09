package com.egrand.sweetdata.database.service.dialect;

/**
 * Oracle方言
 *
 */
public class OracleDBDialect implements DBDialect {

	@Override
	public boolean match(String jdbcUrl) {
		return jdbcUrl.contains(":oracle:");
	}

	@Override
	public String getPageSql(String sql) {
		return "SELECT * FROM ( SELECT TMP.*, ROWNUM ROW_ID FROM ( \n" +
				sql + "\n ) TMP WHERE ROWNUM <= ${OFFSET} + ${LIMIT} ) WHERE ROW_ID > ${OFFSET}";
	}

	@Override
	public String escapeUnderline() {
		return "ESCAPE '/'";
	}
}
