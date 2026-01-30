package org.docverify.client;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class BlockchainClient {

    public void registerHash(UUID documentId, String hash) {
        System.out.println("Hash registrado en blockchain: " + documentId + " -> " + hash);
    }
}
