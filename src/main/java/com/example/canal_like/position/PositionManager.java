package com.example.canal_like.position;

import java.util.Optional;

public interface PositionManager {
    void savePosition(BinLogPosition binLogPosition);
    Optional<BinLogPosition> getPosition();
}
