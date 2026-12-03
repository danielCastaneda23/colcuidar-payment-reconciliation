package com.reconcilitation.reconcilitation.model.services.extraction;

import java.util.List;
import java.util.Map;

import com.google.genai.types.Schema;
import com.google.genai.types.Type;
import com.reconcilitation.reconcilitation.model.enums.Shift;

/**
 * Building Schema creation was based on this doc:
 * https://docs.cloud.google.com/gemini-enterprise-agent-platform/models/capabilities/control-generated-output#examples
 * StatementSchema
 */
public class StatementSchema {

        private StatementSchema() {
        }

        static Schema build() {
                Schema turnExtraction = Schema.builder()
                                .type(Type.Known.OBJECT)
                                .properties(Map.of(
                                                "date",
                                                text("Date of the turn as yyyy-MM-dd", "date",
                                                                null),
                                                "shift",
                                                text("Shift as written (day or night or afternoon-night)",
                                                                null,
                                                                List.of(Shift.DIA.name(), Shift.NOCHE.name(),
                                                                                Shift.TARDE_NOCHE.name()))))
                                .required(List.of("shift"))
                                .propertyOrdering(List.of("date", "shift"))
                                .build();

                return Schema.builder()
                                .type(Type.Known.OBJECT)
                                .properties(Map.of(
                                                "nurseName",
                                                text("Nursing assistant's full name as written, or null", null, null),
                                                "idNumber",
                                                text("Identification number as written, digits only, it does not start with number 3",
                                                                null, null,
                                                                "1234567890", "9876543210"),
                                                "accountNumber",
                                                text("Account number as written, digits only, or null", null, null),
                                                "periodStart",
                                                text("First day of the billing period as yyyy-MM-dd, or null", "date",
                                                                null),
                                                "periodEnd",
                                                text("Last day of the billing period as yyyy-MM-dd, or null", "date",
                                                                null),
                                                "claimedTotal",
                                                integer("Total amount written on the statement in whole pesos, or null"),
                                                "turns",
                                                Schema.builder().type(Type.Known.ARRAY).items(turnExtraction).build()))
                                .required(List.of("nurseName", "idNumber", "periodStart", "periodEnd",
                                                "claimedTotal", "turns"))
                                .build();

        }

        private static Schema text(String description, String format, List<String> possibleResult, Object... example) {
                Schema.Builder builder = Schema.builder()
                                .type(Type.Known.STRING)
                                .nullable(true)
                                .description(description);
                if (format != null) {
                        builder.format(format);
                }
                if (example != null) {
                        builder.example(example);
                }
                if (possibleResult != null) {
                        builder.enum_(possibleResult);
                }
                return builder.build();
        }

        private static Schema integer(String description) {
                return Schema.builder()
                                .type(Type.Known.INTEGER)
                                .nullable(true)
                                .description(description)
                                .build();
        }
}
