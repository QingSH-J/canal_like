package com.example.canal_like.binlog;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.example.canal_like.config.BinLogConfig;
import com.example.canal_like.model.BinLogEvent;
import com.example.canal_like.position.GTIDPositionManager;
import com.example.canal_like.position.PositionManager;
import com.github.shyiko.mysql.binlog.BinaryLogClient;
import com.github.shyiko.mysql.binlog.event.DeleteRowsEventData;
import com.github.shyiko.mysql.binlog.event.EventData;
import com.github.shyiko.mysql.binlog.event.TableMapEventData;
import com.github.shyiko.mysql.binlog.event.UpdateRowsEventData;
import com.github.shyiko.mysql.binlog.event.WriteRowsEventData;

@Service
public class BinLogService implements CommandLineRunner{
    @Autowired
    private BinLogConfig binLogconfig;

    @Autowired
    private ApplicationEventPublisher publisher;

    private final PositionManager positionManager;

    private BinaryLogClient client;

    private final GTIDPositionManager GTIDPositionManager;

    @Autowired
    public BinLogService(PositionManager positionManager, GTIDPositionManager GTIDPositionManager) {
        this.positionManager = positionManager;
        this.GTIDPositionManager = GTIDPositionManager;
    }
    private final Map<Long, String> tableIdToNameMap = new HashMap<>();
    
    @Override
    public void run(String... args) throws Exception{
        this.client = new BinaryLogClient(binLogconfig.getMysql().getHost(), binLogconfig.getMysql().getPort(), binLogconfig.getMysql().getUsername(), binLogconfig.getMysql().getPassword());
        this.client.setServerId(binLogconfig.getMysql().getServerId());
        // Optional<BinLogPosition> startPosition = positionManager.getPosition();
        // if(startPosition.isPresent()){
        //     client.setBinlogFilename(startPosition.get().getFileName());
        //     client.setBinlogPosition(startPosition.get().getPosition());
        // }
        Optional<String> gtidPostion = GTIDPositionManager.getGTIDPosition();
        if(gtidPostion.isPresent()){
            System.out.println("Resuming from GTID Set: " + gtidPostion.get());
            client.setGtidSet(gtidPostion.get());
        }

        
        
        client.registerEventListener(event -> {
            EventData data = event.getData();
            if(data instanceof TableMapEventData){
                TableMapEventData tableMapEvent = (TableMapEventData) data;
                tableIdToNameMap.put(tableMapEvent.getTableId(), tableMapEvent.getTable());
            }

            if(data instanceof WriteRowsEventData){
                WriteRowsEventData writeData = (WriteRowsEventData) data;
                processRowsEvent(writeData.getTableId(), writeData.getRows(), "INSERT");
            }
            if(data instanceof DeleteRowsEventData){
                DeleteRowsEventData deleteData = (DeleteRowsEventData) data;
                processRowsEvent(deleteData.getTableId(), deleteData.getRows(), "DELETE");
            }
            if(data instanceof UpdateRowsEventData){
                UpdateRowsEventData updateData = (UpdateRowsEventData) data;
                List<Serializable[]> afterRows = updateData.getRows().stream().map(entry -> entry.getValue()).toList();
                processRowsEvent(updateData.getTableId(), afterRows, "UPDATE");
            }
        });

        System.out.println("Starting BinLog Client...");
        client.connect();
        System.out.println("BinLog Client connected successfully.");
    }

    private void processRowsEvent(long tableId, List<Serializable[]> rows, String eventType){
        String tableName = tableIdToNameMap.get(tableId);
        if(tableName == null){
            return;
        }
        BinLogEvent binLogEvent = new BinLogEvent(this, tableId, eventType, tableName, rows);
        publisher.publishEvent(binLogEvent);

        // Save with GTID
        String currentPosition = this.client.getGtidSet();
        GTIDPositionManager.saveGTIDPosition(currentPosition);
        System.out.println("Event Type: " + eventType + ", Table: " + tableName + ", Current GTID Set: " + currentPosition);
        // String currentFileName = this.client.getBinlogFilename();
        // long currentPosition = this.client.getBinlogPosition();
        // BinLogPosition binLogPosition = new BinLogPosition(currentFileName, currentPosition);
        // positionManager.savePosition(binLogPosition);
        // System.out.println("Event Type: " + eventType + ", Table: " + tableName + ", Current Position: " + currentPosition + " in File: " + currentFileName);
    }
}
