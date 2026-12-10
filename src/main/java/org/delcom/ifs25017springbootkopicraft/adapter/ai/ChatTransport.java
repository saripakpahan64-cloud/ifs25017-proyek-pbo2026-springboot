package org.delcom.ifs25017springbootkopicraft.adapter.ai;

/** Pengirim pesan ke model bahasa; dipisah agar mudah di-mock pada tes. */
@FunctionalInterface
public interface ChatTransport {
    /** Mengembalikan teks isi balasan model. */
    String complete(String systemPrompt, String userPrompt);
}
