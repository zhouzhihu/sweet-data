package com.egrand.sweetdata.database.service.dialect;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义方言适配器
 */
public class DBDialectAdapter {

    private final List<DBDialect> dialectList = new ArrayList<>();

    public DBDialectAdapter() {
        add(new MySQLDBDialect());
        add(new OracleDBDialect());
        add(new PostgreSQLDBDialect());
        add(new ClickhouseDBDialect());
        add(new DB2DBDialect());
        add(new SQLServerDBDialect());
        add(new SQLServer2005DBDialect());
        add(new DmDBDialect());
        add(new KingbaseSQLDBDialect());
    }

    public void add(DBDialect dialect) {
        this.dialectList.add(0, dialect);
    }

    public DBDialect getDialectFromUrl(String jdbcUrl) {
        for (DBDialect dialect : dialectList) {
            if (dialect.match(jdbcUrl)) {
                return dialect;
            }
        }
        return null;
    }

}
