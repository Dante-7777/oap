package com.hirisun.hcop.oap.sentry.process;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.api.indicator.SubSentryIndicatorType;
import com.hirisun.hcop.oap.process.WorkerMessage;
import com.hirisun.hcop.web.entity.TransactionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.hirisun.hcop.oap.sentry.utils.TransactionEventUtils.transformTransactionEvent;

/**
 * @author: baiMl
 * @title: TransactionEventsCollectorProcess
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/2 16:43 (星期二)
 * @since V2.0
 */
@Service
public class TransactionEventsCollectorProcess extends AbstractEventsCollectorProcess {

    private final Logger LOGGER = LoggerFactory.getLogger(TransactionEventsCollectorProcess.class);



    @Override
    public boolean match(CollectorMessage message) {
        boolean match = super.match(message);
        if (!match) {
            return false;
        }
        String subIndicator = message.getSubIndicator();
        return SubSentryIndicatorType.TRANSACTION_EVENTS.getIndicator().equals(subIndicator);
    }

    @Override
    public void process(WorkerMessage message) {
        try {
            CollectorMessage collectorMessage = message.getMessage();
            ThreadPoolExecutor executor = message.getExecutor();
            Long startProcessTime = System.currentTimeMillis();

            JSONArray transactionEvents = JSON.parseObject(collectorMessage.getMessage().toString(), JSONArray.class);

            List<TransactionEvents> transactionEventsList =
                    new ArrayList<>(this.sentryConfig.getInitialTransactionEventListSize());

            for (int i = 0; i < transactionEvents.size(); i++) {
                JSONObject jsonObject = transactionEvents.getJSONObject(i);
                TransactionEvents newTransactionEvent = transformTransactionEvent(jsonObject);
                transactionEventsList.add(newTransactionEvent);
            }
            int size = transactionEventsList.size();
            LOGGER.info("TransactionEvents数据处理总耗时：" + (System.currentTimeMillis() - startProcessTime));
            LOGGER.info("待入库TransactionEvents数据规模：" + size);
            if (size <= ONCE_NUMBER) {
                //SUBMIT
                executor.execute(() -> this.taskHandler.transactionEventsHandler(transactionEventsList));
                return;
            }

            List<List<TransactionEvents>> splitList = Stream
                    .iterate(0, n -> n + 1)
                    .limit(ONCE_NUMBER)
                    .parallel()
                    .map(a -> transactionEventsList.stream().skip((long) a * ONCE_NUMBER)
                            .limit(ONCE_NUMBER)
                            .parallel()
                            .collect(Collectors.toList()))
                    .collect(Collectors.toList());

            for (List<TransactionEvents> events : splitList) {
                executor.execute(() -> this.taskHandler.transactionEventsHandler(events));
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }
}