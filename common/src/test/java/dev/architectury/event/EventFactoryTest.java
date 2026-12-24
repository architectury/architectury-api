/*
 * This file is part of architectury.
 * Copyright (C) 2020, 2021, 2022 architectury
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */

package dev.architectury.event;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventFactoryTest {
    @Test
    void removalAndClearingInvalidateInvoker() {
        AtomicInteger calls = new AtomicInteger();
        Runnable listener = calls::incrementAndGet;
        Event<Runnable> event = EventFactory.of(listeners -> () -> listeners.forEach(Runnable::run));
        event.register(listener);
        event.register(listener);
        event.invoker().run();
        assertEquals(2, calls.get());
        event.unregister(listener);
        assertTrue(event.isRegistered(listener));
        event.invoker().run();
        assertEquals(3, calls.get());
        event.clearListeners();
        assertFalse(event.isRegistered(listener));
        event.invoker().run();
        assertEquals(3, calls.get());
    }

    @Test
    void reentrantClearDoesNotCacheStaleSnapshot() {
        AtomicInteger calls = new AtomicInteger();
        AtomicReference<Event<Runnable>> reference = new AtomicReference<>();
        Event<Runnable> event = EventFactory.of(listeners -> {
            if (!listeners.isEmpty()) reference.get().clearListeners();
            return () -> listeners.forEach(Runnable::run);
        });
        reference.set(event);
        event.register(calls::incrementAndGet);
        event.register(calls::incrementAndGet);
        event.invoker();
        event.invoker().run();
        assertEquals(0, calls.get());
    }

    @Test
    void concurrentRegistrationsAreAllRetained() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        Event<Runnable> event = EventFactory.of(listeners -> () -> listeners.forEach(Runnable::run));
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> tasks = new ArrayList<>();
        try {
            for (int i = 0; i < 8; i++) {
                tasks.add(executor.submit(() -> {
                    start.await();
                    for (int j = 0; j < 500; j++) event.register(calls::incrementAndGet);
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> task : tasks) task.get(10, TimeUnit.SECONDS);
            event.invoker().run();
            assertEquals(4000, calls.get());
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void reentrantRegistrationDoesNotCacheStaleSnapshot() {
        AtomicInteger calls = new AtomicInteger();
        AtomicReference<Event<Runnable>> reference = new AtomicReference<>();
        Event<Runnable> event = EventFactory.of(listeners -> {
            reference.get().register(calls::incrementAndGet);
            return () -> listeners.forEach(Runnable::run);
        });
        reference.set(event);
        event.invoker();
        event.invoker().run();
        assertEquals(1, calls.get());
    }

    @Test
    void registrationDuringInvokerBuildDoesNotCacheStaleSnapshot() throws Exception {
        CountDownLatch building = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger calls = new AtomicInteger();
        Event<Runnable> event = EventFactory.of(listeners -> {
            building.countDown();
            try {
                if (!release.await(5, TimeUnit.SECONDS)) throw new AssertionError("factory timed out");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError(e);
            }
            return () -> listeners.forEach(Runnable::run);
        });
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Runnable> first = executor.submit(event::invoker);
            assertTrue(building.await(5, TimeUnit.SECONDS));
            Future<?> registration = executor.submit(() -> event.register(calls::incrementAndGet));
            registration.get(5, TimeUnit.SECONDS);
            release.countDown();
            first.get(5, TimeUnit.SECONDS);
            event.invoker().run();
            assertEquals(1, calls.get());
        } finally {
            release.countDown();
            executor.shutdownNow();
        }
    }
}
