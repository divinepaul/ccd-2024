package jchess.core;

import jchess.communication.out.CommObject;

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

    @Override
    public boolean equals(final Object obj) {
        if (!(obj instanceof CommObject)) {
            return false;
        }
        return ((CommObject) obj).getId().equals(this.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
