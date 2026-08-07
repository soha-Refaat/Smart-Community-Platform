package com.smartcommunity.platform.util;

import com.smartcommunity.platform.model.*;
import org.springframework.data.jpa.domain.Specification;

public class RequestSpecifications {
    public RequestSpecifications(){}
    public static Specification<Request> withFilters(String city, Category category,
                                                     Priority priority, RequestStatus status,
                                                     Long ownerId){
        return (root,query,cb)-> {
            var predicates = cb.conjunction();
            if (city != null && !city.isEmpty()) {
                predicates = cb.and(predicates, cb.equal(cb.lower(root.get("city")), city.toLowerCase()));
            }
            if (category != null) {
                predicates = cb.and(predicates, cb.equal(root.get("category"), category));
            }
            if (priority != null) {
                predicates = cb.and(predicates, cb.equal(root.get("priority"), priority));
            }
            if (status != null) {
                predicates = cb.and(predicates, cb.equal(root.get("status"), status));
            }
            if (ownerId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("user").get("id"), ownerId));
            }
            return predicates;
        };


    }
}
