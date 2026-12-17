package org.arkecosystem.crypto.transactions.types;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import org.arkecosystem.crypto.encoding.Hex;
import org.arkecosystem.crypto.enums.CoreTransactionTypes;
import org.arkecosystem.crypto.enums.TransactionTypeGroup;

public class BlsPublicKeyRegistration extends Transaction {
    private static final int BLS_PUBLIC_KEY_LENGTH = 48;

    @Override
    public int getTransactionType() {
        return CoreTransactionTypes.BLS_PUBLIC_KEY_REGISTRATION.getValue();
    }

    @Override
    public int getTransactionTypeGroup() {
        return TransactionTypeGroup.CORE.getValue();
    }

    @Override
    public HashMap<String, Object> assetToHashMap() {
        HashMap<String, Object> blsPublicKey = new HashMap<>();
        if (this.asset.blsPublicKeyAsset.oldBlsPublicKey != null) {
            blsPublicKey.put("oldBlsPublicKey", this.asset.blsPublicKeyAsset.oldBlsPublicKey);
        }
        blsPublicKey.put("newBlsPublicKey", this.asset.blsPublicKeyAsset.newBlsPublicKey);

        HashMap<String, Object> asset = new HashMap<>();
        asset.put("blsPublicKey", blsPublicKey);
        return asset;
    }

    @Override
    public byte[] serialize() {
        if (this.asset.blsPublicKeyAsset.newBlsPublicKey == null) {
            throw new IllegalStateException("A new BLS public key is required");
        }

        boolean hasOldKey = this.asset.blsPublicKeyAsset.oldBlsPublicKey != null;

        ByteBuffer buffer = ByteBuffer.allocate(1 + (hasOldKey ? 2 : 1) * BLS_PUBLIC_KEY_LENGTH);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        buffer.put((byte) (hasOldKey ? 1 : 0));
        if (hasOldKey) {
            buffer.put(Hex.decode(this.asset.blsPublicKeyAsset.oldBlsPublicKey));
        }
        buffer.put(Hex.decode(this.asset.blsPublicKeyAsset.newBlsPublicKey));

        return buffer.array();
    }

    @Override
    public void deserialize(ByteBuffer buffer) {
        if (buffer.get() == 1) {
            this.asset.blsPublicKeyAsset.oldBlsPublicKey = readBlsPublicKey(buffer);
        }
        this.asset.blsPublicKeyAsset.newBlsPublicKey = readBlsPublicKey(buffer);
    }

    private static String readBlsPublicKey(ByteBuffer buffer) {
        byte[] publicKey = new byte[BLS_PUBLIC_KEY_LENGTH];
        buffer.get(publicKey);
        return Hex.encode(publicKey);
    }
}
