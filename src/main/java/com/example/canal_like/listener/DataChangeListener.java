package com.example.canal_like.listener;

import java.io.Serializable;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.example.canal_like.model.BinLogEvent;

@Component
public class DataChangeListener {
    @EventListener
    public void handleBinLogEvent(BinLogEvent event){
        System.out.println("表名：" +event.getTableName());
        System.out.println("事件类型：" +event.getEventType());

        int rowcount = 1;
        for(Serializable[] row : event.getRows()){
            System.out.print("行" + rowcount++ + ": ");
            for(Serializable field : row){
                System.out.print(field + " ");
            }
            System.out.println();
        }
        System.out.println("-----");
    }
}
