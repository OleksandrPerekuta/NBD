package com.operekuta.nbd.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class SimpleJsonParser {

    private String input;
    private int position;

    Object parse(String json) {
        input = json;
        position = 0;
        Object value = parseValue();
        skipWhitespace();
        if (position != input.length()) {
            throw error("Unexpected characters after JSON value");
        }
        return value;
    }

    private Object parseValue() {
        skipWhitespace();
        if (position >= input.length()) {
            throw error("Unexpected end of JSON");
        }

        return switch (input.charAt(position)) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 't' -> parseLiteral("true", Boolean.TRUE);
            case 'f' -> parseLiteral("false", Boolean.FALSE);
            case 'n' -> parseLiteral("null", null);
            default -> parseNumber();
        };
    }

    private Map<String, Object> parseObject() {
        expect('{');
        Map<String, Object> object = new LinkedHashMap<>();
        skipWhitespace();
        if (consume('}')) {
            return object;
        }

        while (true) {
            skipWhitespace();
            if (position >= input.length() || input.charAt(position) != '"') {
                throw error("Expected JSON object key");
            }
            String key = parseString();
            skipWhitespace();
            expect(':');
            object.put(key, parseValue());
            skipWhitespace();
            if (consume('}')) {
                return object;
            }
            expect(',');
        }
    }

    private List<Object> parseArray() {
        expect('[');
        List<Object> array = new ArrayList<>();
        skipWhitespace();
        if (consume(']')) {
            return array;
        }

        while (true) {
            array.add(parseValue());
            skipWhitespace();
            if (consume(']')) {
                return array;
            }
            expect(',');
        }
    }

    private String parseString() {
        expect('"');
        StringBuilder value = new StringBuilder();
        while (position < input.length()) {
            char character = input.charAt(position++);
            if (character == '"') {
                return value.toString();
            }
            if (character != '\\') {
                value.append(character);
                continue;
            }

            if (position >= input.length()) {
                throw error("Unfinished JSON escape");
            }
            char escape = input.charAt(position++);
            switch (escape) {
                case '"', '\\', '/' -> value.append(escape);
                case 'b' -> value.append('\b');
                case 'f' -> value.append('\f');
                case 'n' -> value.append('\n');
                case 'r' -> value.append('\r');
                case 't' -> value.append('\t');
                case 'u' -> value.append(parseUnicodeEscape());
                default -> throw error("Unsupported JSON escape: " + escape);
            }
        }
        throw error("Unfinished JSON string");
    }

    private char parseUnicodeEscape() {
        if (position + 4 > input.length()) {
            throw error("Incomplete unicode escape");
        }
        String hexadecimal = input.substring(position, position + 4);
        position += 4;
        try {
            return (char) Integer.parseInt(hexadecimal, 16);
        } catch (NumberFormatException exception) {
            throw error("Invalid unicode escape");
        }
    }

    private Object parseNumber() {
        int start = position;
        if (consume('-')) {
            // The numeric body is parsed below.
        }
        consumeDigits();
        if (consume('.')) {
            consumeDigits();
        }
        if (consume('e') || consume('E')) {
            consume('+');
            consume('-');
            consumeDigits();
        }
        if (start == position) {
            throw error("Invalid JSON value");
        }
        return new BigDecimal(input.substring(start, position));
    }

    private Object parseLiteral(String literal, Object value) {
        if (!input.startsWith(literal, position)) {
            throw error("Invalid JSON literal");
        }
        position += literal.length();
        return value;
    }

    private void consumeDigits() {
        int start = position;
        while (position < input.length() && Character.isDigit(input.charAt(position))) {
            position++;
        }
        if (start == position) {
            throw error("Expected JSON digit");
        }
    }

    private void skipWhitespace() {
        while (position < input.length() && Character.isWhitespace(input.charAt(position))) {
            position++;
        }
    }

    private boolean consume(char expected) {
        if (position < input.length() && input.charAt(position) == expected) {
            position++;
            return true;
        }
        return false;
    }

    private void expect(char expected) {
        if (!consume(expected)) {
            throw error("Expected '" + expected + "'");
        }
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(message + " at position " + position);
    }
}
