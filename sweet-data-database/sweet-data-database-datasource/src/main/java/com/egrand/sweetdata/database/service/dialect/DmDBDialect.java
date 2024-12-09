package com.egrand.sweetdata.database.service.dialect;

/**
 * @description: 达梦数据库方言
 * @author: qijiantuoluowang
 * @create: 2020-12-09 19:33
 **/
public class DmDBDialect implements DBDialect {

	@Override
	public boolean match(String jdbcUrl) {
		return jdbcUrl.contains(":dm:");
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

