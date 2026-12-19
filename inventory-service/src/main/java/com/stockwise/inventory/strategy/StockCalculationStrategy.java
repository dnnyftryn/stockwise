
package com.stockwise.inventory.strategy;

import org.springframework.stereotype.Component;

import com.stockwise.inventory.enums.MovementType;

@Component
public class StockCalculationStrategy {

    public Integer calculate(
            Integer currentQuantity,
            Integer movementQuantity,
            MovementType movementType) {

        if (currentQuantity == null || movementQuantity == null
                || movementQuantity <= 0) {
            throw new IllegalArgumentException(
                "Stock quantities must be valid and greater than 0."
            );
        }

        if (movementType == MovementType.IN) {
            try {
                return Math.addExact(currentQuantity, movementQuantity);
            } catch (ArithmeticException exception) {
                throw new IllegalStateException(
                    "Stock quantity exceeds the maximum allowed value."
                );
            }
        }

        if (movementType == MovementType.OUT) {
            if (movementQuantity > currentQuantity) {
                throw new IllegalStateException(
                    "Insufficient stock. Available quantity: "
                    + currentQuantity
                );
            }

            return currentQuantity - movementQuantity;
        }

        throw new IllegalArgumentException("Invalid stock movement type.");
    }
}
