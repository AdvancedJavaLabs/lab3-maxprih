package org.itmo.lab3;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import org.apache.hadoop.io.Writable;

public class SortData implements Writable {

    private String category;
    private int quantity;

    public SortData() {}

    public SortData(String category, int quantity) {
        this.category = category;
        this.quantity = quantity;
    }

    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeUTF(category);
        out.writeInt(quantity);
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        category = in.readUTF();
        quantity = in.readInt();
    }
}

