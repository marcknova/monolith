package com.automarket.monolith.vehicle.specification;

import com.automarket.monolith.vehicle.Vehicle;
import com.automarket.monolith.vehicle.VehicleStatus;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class VehicleSpecs {
    public static Specification<Vehicle> hasMake(String make) {
        return (root, query, cb) -> {
            if (make == null || make.trim().isEmpty()) {
                return null;
            }
            return cb.like(cb.lower(root.get("make")), "%" + make.toLowerCase() + "%");
        };
    }

    public static Specification<Vehicle> hasStatus(VehicleStatus status) {
        return (root, query, cb) -> {
            if (status == null) {
                return null;
            }
            return cb.equal(root.get("status"), status.name());
        };
    }

    public static Specification<Vehicle> priceGreaterThanOrEqual(BigDecimal min) {
        return (root, query, cb) -> {
            if (min == null) {
                return null;
            }
            return cb.greaterThanOrEqualTo(root.get("price"), min);
        };
    }

    public static Specification<Vehicle> priceLessThanOrEqual(BigDecimal max) {
        return (root, query, cb) -> {
            if (max == null) {
                return null;
            }
            return cb.lessThanOrEqualTo(root.get("price"), max);
        };
    }

    public static Specification<Vehicle> yearEquals(Integer year) {
        return (root, query, cb) -> {
            if (year == null) {
                return null;
            }
            return cb.equal(root.get("year"), year);
        };
    }
}
