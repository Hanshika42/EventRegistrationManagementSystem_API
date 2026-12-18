package com.example.eventregisteration.service;

import org.bson.Document;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Service
public class SequenceGeneratorService {

    private static final String COUNTER_COLLECTION = "database_sequences";

    private final MongoTemplate mongoTemplate;

    public SequenceGeneratorService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public long generateSequence(String sequenceName) {
        Document counter = mongoTemplate.findAndModify(
            Query.query(where("_id").is(sequenceName)),
            new Update().inc("seq", 1L),
            FindAndModifyOptions.options().returnNew(true).upsert(true),
            Document.class,
            COUNTER_COLLECTION
        );

        if (counter == null || counter.get("seq") == null) {
            throw new IllegalStateException(
                "Unable to generate numeric ID for sequence: " + sequenceName
            );
        }

        return ((Number) counter.get("seq")).longValue();
    }
}
