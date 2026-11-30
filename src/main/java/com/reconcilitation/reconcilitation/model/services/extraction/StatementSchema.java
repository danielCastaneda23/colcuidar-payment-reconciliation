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
                                                text("Date of the turn as yyyy-MM-dd, or null if not legible", "date",
                                                                null),
                                                "shift",
                                                text("Shift as written (day or night), or null", null,
                                                                List.of(Shift.DAY.name(), Shift.NIGHT.name()))))
                                .required(List.of("date", "shift"))
                                .propertyOrdering(List.of("date", "shift"))
                                .build();

                return Schema.builder()
                                .type(Type.Known.OBJECT)
                                .properties(Map.of(
                                                "nurseName",
                                                text("Nursing assistant's full name as written, or null", null, null),
                                                "idNumber",
                                                text("Identification number as written, digits only, or null", null,
                                                                null),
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
                                                "notes",
                                                text("Any extra remark written on the statement, copied as is, or null",
                                                                null, null),
                                                "turns",
                                                Schema.builder().type(Type.Known.ARRAY).items(turnExtraction).build()))
                                .required(List.of("nurseName", "idNumber", "periodStart", "periodEnd",
                                                "claimedTotal", "notes", "turns"))
                                .build();

        }

        private static Schema text(String description, String format, List<String> possibleResult) {
                Schema.Builder builder = Schema.builder()
                                .type(Type.Known.STRING)
                                .nullable(true)
                                .description(description);
                if (format != null) {
                        builder.format(format);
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
