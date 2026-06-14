package com.example.aidemo.model;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.lang.Nullable;

@Data
@Builder
public class MessageImpl implements Message {
    
    private MessageType messageType;

    private String text;

    private Map<String, Object> metadata;


    @Override
    public @Nullable MessageType getMessageType(){
        return messageType;
    }

    @Override
    public String getText() {
        return text;
    }

	/**
	 * Get the metadata associated with the content.
	 * @return the metadata associated with the content
	 */
    @Override
	public Map<String, Object> getMetadata() {
        return metadata;
    }
}
