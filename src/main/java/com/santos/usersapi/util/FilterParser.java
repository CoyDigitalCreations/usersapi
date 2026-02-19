package com.santos.usersapi.util;

import com.santos.usersapi.exception.InvalidFilterException;
import org.springframework.stereotype.Component;

@Component
public class FilterParser {

    public FilterCriteria parse(String filter) {
        if (filter == null || filter.isBlank()) {
            throw new InvalidFilterException("Filter parameter cannot be empty");
        }

        // Dividir por el símbolo "+" (codificado como %2B en URL, pero en el código es
        // "+")
        String[] parts = filter.split("\\+");

        if (parts.length != 3) {
            throw new InvalidFilterException("Invalid filter format. Expected: attribute+operator+value");
        }

        String attribute = parts[0].trim();
        String operator = parts[1].trim();
        String value = parts[2].trim();

        // Validar atributos permitidos
        if (!isValidAttribute(attribute)) {
            throw new InvalidFilterException("Invalid attribute: " + attribute +
                    ". Allowed: email, id, name, phone, tax_id, created_at");
        }

        // Validar operadores permitidos
        if (!isValidOperator(operator)) {
            throw new InvalidFilterException("Invalid operator: " + operator +
                    ". Allowed: co, eq, sw, ew");
        }

        return new FilterCriteria(attribute, operator, value);
    }

    private boolean isValidAttribute(String attribute) {
        return attribute.matches("email|id|name|phone|tax_id|created_at");
    }

    private boolean isValidOperator(String operator) {
        return operator.matches("co|eq|sw|ew");
    }

    // Clase interna para transportar los criterios de filtro
    public static class FilterCriteria {
        private final String attribute;
        private final String operator;
        private final String value;

        public FilterCriteria(String attribute, String operator, String value) {
            this.attribute = attribute;
            this.operator = operator;
            this.value = value;
        }

        public String getAttribute() {
            return attribute;
        }

        public String getOperator() {
            return operator;
        }

        public String getValue() {
            return value;
        }
    }
}