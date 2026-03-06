package com.hirisun.hcop.oap.sentry.process;

import com.hirisun.hcop.web.entity.IssueEvents;
import com.hirisun.hcop.web.entity.Issues;
import com.hirisun.hcop.web.entity.TransactionEvents;
import com.hirisun.hcop.web.repository.IssueEventsRepository;
import com.hirisun.hcop.web.repository.IssuesRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: 商旭文
 * @title: AppProject
 * @projectName: 海联APM应用性能监控系统V2.0-RELEASE
 * @depart 北邮
 * @description:
 * @date: 2022/12/5 9:00
 */
@Component
public class TaskHandler {
    private final Logger LOGGER = LoggerFactory.getLogger(TaskHandler.class);
    private final MongoTemplate mongoTemplate;
    @Resource
    private IssuesRepository issuesRepository;
    @Resource
    private IssueEventsRepository issueEventsRepository;

    public TaskHandler(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public void transactionEventsHandler(List<TransactionEvents> eventLists) {
        Map<String, List<TransactionEvents>> transactionEventListMap = new HashMap<>();
        for (TransactionEvents event : eventLists) {
            if (!transactionEventListMap.containsKey(event.getProjectId())) {
                transactionEventListMap.put(event.getProjectId(), new ArrayList<>());
            }
            List<TransactionEvents> currentTransactionEventList = transactionEventListMap.get(event.getProjectId());
            currentTransactionEventList.add(event);
            transactionEventListMap.put(event.getProjectId(), currentTransactionEventList);
        }
        try {
            for (Map.Entry<String, List<TransactionEvents>> entry : transactionEventListMap.entrySet()) {
                this.mongoTemplate.insert(entry.getValue(),
                        TransactionEvents.class.getAnnotation(Document.class).value() + "_" +
                                entry.getKey());
            }
        } catch (DuplicateKeyException e) {
            LOGGER.info(Thread.currentThread().getName() + ":处理任务出错！有重复主键值！数据规模:" +
                    eventLists.size());
            LOGGER.error(e.getMessage());
            for (Map.Entry<String, List<TransactionEvents>> entry : transactionEventListMap.entrySet()) {
                List<Pair<Query, Update>> upsertList = new ArrayList<>(eventLists.size());
                entry.getValue().forEach(data -> {
                    Query query = new Query(new Criteria(TransactionEvents.Fields.id).is(data.getId()));
                    Update update = new Update();
                    update.setOnInsert(TransactionEvents.Fields.title, data.getTitle());
                    update.setOnInsert(TransactionEvents.Fields.operation, data.getOperation());
                    update.setOnInsert(TransactionEvents.Fields.projectId, data.getProjectId());
                    update.setOnInsert(TransactionEvents.Fields.platform, data.getPlatform());
                    update.setOnInsert(TransactionEvents.Fields.ip, data.getIp());
                    update.setOnInsert(TransactionEvents.Fields.startTimestamp, data.getStartTimestamp());
                    update.setOnInsert(TransactionEvents.Fields.endTimestamp, data.getEndTimestamp());
                    update.setOnInsert(TransactionEvents.Fields.duration, data.getDuration());
                    update.setOnInsert(TransactionEvents.Fields.measurements, data.getMeasurements());
                    update.setOnInsert(TransactionEvents.Fields.tags, data.getTags());
                    update.setOnInsert(TransactionEvents.Fields.currentVisitUuid,
                            data.getCurrentVisitUuid());

                    Pair<Query, Update> updatePair = Pair.of(query, update);

                    upsertList.add(updatePair);
                });
                BulkOperations operations =   this.mongoTemplate
                        .bulkOps(BulkOperations.BulkMode.ORDERED,
                                TransactionEvents.class.getAnnotation(Document.class).value() + "_" +
                                        entry.getKey()).upsert(upsertList);
                operations.execute();
            }
        }
    }

    public void issueEventsHandler(List<IssueEvents> eventLists) {
            Map<String, List<IssueEvents>> issueEventListMap = new HashMap<>();
            for (IssueEvents event : eventLists) {
                if (!issueEventListMap.containsKey(event.getSentryProjectId())) {
                    issueEventListMap.put(event.getSentryProjectId(), new ArrayList<>());
                }
                List<IssueEvents> currentIssueEventList = issueEventListMap.get(event.getSentryProjectId());
                currentIssueEventList.add(event);
                issueEventListMap.put(event.getPlatform(), currentIssueEventList);
            }
            try {
                for (Map.Entry<String, List<IssueEvents>> entry : issueEventListMap.entrySet()) {
                    issueEventsRepository.getMongoTemplate().insert(entry.getValue(),
                            IssueEvents.class.getAnnotation(Document.class).value() + "_" + entry.getKey());
                }
            } catch (DuplicateKeyException e) {
                for (Map.Entry<String, List<IssueEvents>> entry : issueEventListMap.entrySet()) {
                    List<Pair<Query, Update>> upsertList = new ArrayList<>(eventLists.size());

                    entry.getValue().forEach(data -> {
                        Query query = new Query(new Criteria(IssueEvents.Fields.id).is(data.getId()));

                        Update update = new Update();
                        update.setOnInsert(IssueEvents.Fields.timestamp, data.getTimestamp());
                        update.setOnInsert(IssueEvents.Fields.sentryProjectId, data.getSentryProjectId());
                        update.setOnInsert(IssueEvents.Fields.issueId, data.getIssueId());
                        update.setOnInsert(IssueEvents.Fields.type, data.getType());
                        update.setOnInsert(IssueEvents.Fields.value, data.getValue());
                        update.setOnInsert(IssueEvents.Fields.title, data.getTitle());
                        update.setOnInsert(IssueEvents.Fields.location, data.getLocation());
                        update.setOnInsert(IssueEvents.Fields.user, data.getUser());
                        update.setOnInsert(IssueEvents.Fields.platform, data.getPlatform());
                        update.setOnInsert(IssueEvents.Fields.dateReceived, data.getDateReceived());
                        update.setOnInsert(IssueEvents.Fields.culprit, data.getCulprit());
                        update.setOnInsert(IssueEvents.Fields.dateCreated, data.getDateCreated());
                        update.setOnInsert(IssueEvents.Fields.offset, data.getOffset());
                        update.setOnInsert(IssueEvents.Fields.tags, data.getTags());
                        update.setOnInsert(IssueEvents.Fields.contexts, data.getContexts());
                        update.setOnInsert(IssueEvents.Fields.currentVisitUuid, data.getCurrentVisitUuid());

                        Pair<Query, Update> updatePair = Pair.of(query, update);

                        upsertList.add(updatePair);
                    });
                    BulkOperations operations = issueEventsRepository.getMongoTemplate()
                            .bulkOps(BulkOperations.BulkMode.ORDERED,
                                    IssueEvents.class.getAnnotation(Document.class).value() + "_" +
                                            entry.getKey()).upsert(upsertList);
                    operations.execute();
                }
            }
    }

    public void issuesHandler(List<Issues> issuesUpsertList) {
        List<Pair<Query, Update>> upsertList = new ArrayList<>(issuesUpsertList.size());
        issuesUpsertList.forEach(data -> {
            Query query = new Query(new Criteria(Issues.Fields.id).is(data.getId()));

            Update update = new Update();

            update.setOnInsert(Issues.Fields.sentryProjectId, data.getSentryProjectId());
            update.setOnInsert(Issues.Fields.type, data.getType());
            update.setOnInsert(Issues.Fields.culprit, data.getCulprit());
            update.setOnInsert(Issues.Fields.fileName, data.getFileName());
            update.setOnInsert(Issues.Fields.value, data.getValue());
            update.setOnInsert(Issues.Fields.startTimestamp, data.getStartTimestamp());
            update.set(Issues.Fields.endTimestamp, data.getEndTimestamp());
            update.setOnInsert(Issues.Fields.handlers, data.getHandlers());
            update.setOnInsert(Issues.Fields.status, data.getStatus());

            Pair<Query, Update> updatePair = Pair.of(query, update);

            upsertList.add(updatePair);
        });
        BulkOperations operations =
                issuesRepository.getMongoTemplate().bulkOps(BulkOperations.BulkMode.ORDERED, Issues.class)
                        .upsert(upsertList);

        operations.execute();

    }
}
