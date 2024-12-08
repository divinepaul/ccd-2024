package jchess.core;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class CoreObject {
    private final static AtomicInteger ID_GENERATOR = new AtomicInteger();
    private final BigInteger id;

    CoreObject() {
        this.id = BigInteger.valueOf(ID_GENERATOR.incrementAndGet());
    }

    public BigInteger getId() {
        return this.id;
    }
}
