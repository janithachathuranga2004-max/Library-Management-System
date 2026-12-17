package com.janitha.library;

import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public class DbUtils {
    public static DefaultTableModel from(ResultSet resultSet) throws SQLException {
        ResultSetMetaData meta = resultSet.getMetaData();
        int count = meta.getColumnCount();
        DefaultTableModel model = new DefaultTableModel();
        for (int i = 1; i <= count; i++) model.addColumn(meta.getColumnLabel(i));
        while (resultSet.next()) {
            Object[] row = new Object[count];
            for (int i = 1; i <= count; i++) row[i - 1] = resultSet.getObject(i);
            model.addRow(row);
        }
        return model;
    }
}
