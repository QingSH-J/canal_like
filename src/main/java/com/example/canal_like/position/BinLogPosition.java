package com.example.canal_like.position;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BinLogPosition {
    private String fileName;
    private long position;
}
