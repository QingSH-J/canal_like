package com.example.canal_like.model;

import java.io.Serializable;
import java.util.List;

import org.springframework.context.ApplicationEvent;


public class BinLogEvent extends ApplicationEvent{
    private final Long tableId;
    private final String eventType;
    private final String tableName;
    private final List<Serializable[]> rows;

    public BinLogEvent(Object source, Long tableId, String eventType, String tableName, List<Serializable[]> rows){
        super(source);
        this.tableId = tableId;
        this.eventType = eventType;
        this.tableName = tableName;
        this.rows = rows;
    }

    public String getTableName() {
        return tableName;
    }
    public Long getTableId() {
        return tableId;
    }
    public String getEventType() {
        return eventType;
    }
    public List<Serializable[]> getRows() {
        return rows;
    }
}
