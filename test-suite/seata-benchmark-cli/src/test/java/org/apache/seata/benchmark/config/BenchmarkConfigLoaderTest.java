/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.seata.benchmark.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BenchmarkConfigLoaderTest {

    // TPS, threads, duration, warmup, rollback %, branches, SAGA timeout, validation error.
    @ParameterizedTest
    @CsvSource({
        "0, , , , , , , targetTps must be positive",
        "-1, , , , , , , targetTps must be positive",
        " , 0, , , , , , threads must be positive",
        " , -1, , , , , , threads must be positive",
        " , , 0, , , , , duration must be positive",
        " , , -1, , , , , duration must be positive",
        " , , , -1, , , , warmupDuration cannot be negative",
        " , , , , -1, , , rollbackPercentage must be between 0 and 100",
        " , , , , 101, , , rollbackPercentage must be between 0 and 100",
        " , , , , , -1, , branches cannot be negative",
        " , , , , , , -1, sagaTimeoutMs cannot be negative"
    })
    void rejectsInvalidExplicitNumericOptions(
            Integer targetTps,
            Integer threads,
            Integer duration,
            Integer warmupDuration,
            Integer rollbackPercentage,
            Integer branches,
            Integer sagaTimeoutMs,
            String message) {
        BenchmarkConfig config = mergeNumbers(
                configuredDefaults(),
                targetTps,
                threads,
                duration,
                warmupDuration,
                rollbackPercentage,
                branches,
                sagaTimeoutMs);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, config::validate);
        assertEquals(message, exception.getMessage());
    }

    @Test
    void omittedNumericOptionsPreserveConfiguredValues() {
        BenchmarkConfig config = mergeNumbers(configuredDefaults(), null, null, null, null, null, null, null);

        assertDoesNotThrow(config::validate);
        assertEquals(20000, config.getTargetTps());
        assertEquals(2, config.getThreads());
        assertEquals(30, config.getDuration());
        assertEquals(5, config.getWarmupDuration());
        assertEquals(10, config.getRollbackPercentage());
        assertEquals(3, config.getBranches());
        assertEquals(500, config.getSagaTimeoutMs());
    }

    @Test
    void explicitZeroOptionsOverrideNonZeroConfiguredValues() {
        BenchmarkConfig config = mergeNumbers(configuredDefaults(), null, null, null, 0, 0, 0, 0);

        assertDoesNotThrow(config::validate);
        assertEquals(0, config.getWarmupDuration());
        assertEquals(0, config.getRollbackPercentage());
        assertEquals(0, config.getBranches());
        assertEquals(0, config.getSagaTimeoutMs());
    }

    @Test
    void validExplicitOptionsOverrideConfiguredValues() {
        BenchmarkConfig config = mergeNumbers(configuredDefaults(), 100, 1, 60, 2, 100, 1, 1000);

        assertDoesNotThrow(config::validate);
        assertEquals(100, config.getTargetTps());
        assertEquals(1, config.getThreads());
        assertEquals(60, config.getDuration());
        assertEquals(2, config.getWarmupDuration());
        assertEquals(100, config.getRollbackPercentage());
        assertEquals(1, config.getBranches());
        assertEquals(1000, config.getSagaTimeoutMs());
    }

    private static BenchmarkConfig configuredDefaults() {
        BenchmarkConfig config = new BenchmarkConfig();
        config.setTargetTps(20000);
        config.setThreads(2);
        config.setDuration(30);
        config.setWarmupDuration(5);
        config.setRollbackPercentage(10);
        config.setBranches(3);
        config.setSagaTimeoutMs(500);
        return config;
    }

    private static BenchmarkConfig mergeNumbers(
            BenchmarkConfig config,
            Integer targetTps,
            Integer threads,
            Integer duration,
            Integer warmupDuration,
            Integer rollbackPercentage,
            Integer branches,
            Integer sagaTimeoutMs) {
        return BenchmarkConfigLoader.merge(
                config,
                null,
                null,
                targetTps,
                threads,
                duration,
                warmupDuration,
                null,
                null,
                rollbackPercentage,
                branches,
                null,
                null,
                null,
                null,
                null,
                sagaTimeoutMs);
    }
}
