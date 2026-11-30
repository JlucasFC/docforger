package br.com.engrenalabs.infrasctrure.ia;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.lang.reflect.*;
import java.util.List;

final class JsonResponseParser {
    private final ObjectMapper mapper;

    JsonResponseParser(ObjectMapper mapper) {
        this.mapper = mapper.copy().enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    }

    <T> T parse(String raw, Class<T> type) {
        if (raw == null || raw.isBlank())
            throw new AiResponseException("Resposta vazia.");
        // Aceita JSON puro ou um objeto envolvido por cercas Markdown/prosa.
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start < 0 || end < start)
            throw new AiResponseException("Nenhum objeto JSON completo; resposta possivelmente truncada.");
        try {
            JsonNode node = mapper.readTree(raw.substring(start, end + 1));
            validate(node, type, "$");
            return mapper.treeToValue(node, type);
        } catch (JsonProcessingException e) {
            // Não inclui conteúdo da resposta nem mensagens do provedor.
            throw new AiResponseException("JSON inválido ou incompleto (" + e.getClass().getSimpleName() + ").");
        }
    }

    private void validate(JsonNode node, Type type, String path) {
        if (node == null || node.isNull()) throw new AiResponseException("Campo ausente ou nulo: " + path);
        if (type instanceof ParameterizedType list && list.getRawType() == List.class) {
            if (!node.isArray()) throw new AiResponseException("Esperado array em " + path);
            for (int i = 0; i < node.size(); i++)
                validate(node.get(i), list.getActualTypeArguments()[0], path + "[" + i + "]");
        } else if (type == String.class) {
            if (!node.isTextual() || node.asText().isBlank())
                throw new AiResponseException("Esperado texto não vazio em " + path);
        } else if (type == boolean.class || type == Boolean.class) {
            if (!node.isBoolean()) throw new AiResponseException("Esperado booleano em " + path);
        } else if (type instanceof Class<?> cls && cls.isRecord()) {
            if (!node.isObject()) throw new AiResponseException("Esperado objeto em " + path);
            for (RecordComponent field : cls.getRecordComponents())
                validate(node.get(field.getName()), field.getGenericType(), path + "." + field.getName());
        } else throw new IllegalArgumentException("Tipo de resposta não suportado: " + type);
    }

    String schema(Class<?> type) {
        return example(type).toPrettyString();
    }

    private JsonNode example(Type type) {
        if (type instanceof ParameterizedType list && list.getRawType() == List.class)
            return mapper.createArrayNode().add(example(list.getActualTypeArguments()[0]));
        if (type == String.class) return mapper.getNodeFactory().textNode("texto");
        if (type == boolean.class || type == Boolean.class) return mapper.getNodeFactory().booleanNode(false);
        if (type instanceof Class<?> cls && cls.isRecord()) {
            var object = mapper.createObjectNode();
            for (RecordComponent field : cls.getRecordComponents())
                object.set(field.getName(), example(field.getGenericType()));
            return object;
        }
        throw new IllegalArgumentException("Tipo de resposta não suportado: " + type);
    }
}
