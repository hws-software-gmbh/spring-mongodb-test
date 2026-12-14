/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2026 HWS Software GmbH, Jimi Steidl <www.hws-software.com>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.hwssoftware.example.mongodb;

import com.hwssoftware.example.MongoDbTest;
import com.hwssoftware.example.util.InsertPeople;
import com.hwssoftware.example.util.InsertProducts;
import com.hwssoftware.example.util.InsertSalesDepartment;
import com.hwssoftware.springmongotest.MongoDBTest;
import com.hwssoftware.springmongotest.MongoDBTestConfig;
import com.mongodb.client.MongoClient;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@MongoDBTestConfig(keep = {"department"})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class KeepCollectionsTest extends MongoDbTest {
    @Autowired
    private MongoClient client;

    @Test
    @Order(1)
    @MongoDBTest
    @InsertPeople
    @InsertProducts
    @InsertSalesDepartment
    public void documentsAreInserted() {
        assertThat(count("default_db", "person")).isEqualTo(2);
        assertThat(count("default_db", "department")).isEqualTo(1);
        assertThat(count("product_db", "product")).isEqualTo(2);
    }

    @Test
    @Order(2)
    @MongoDBTest(keep = {"person"})
    public void cleanupKeepsCollectionsFromClassAndMethod() {
        assertThat(count("default_db", "person")).isEqualTo(2);
        assertThat(count("default_db", "department")).isEqualTo(1);
        assertThat(count("product_db", "product")).isZero();
    }

    @Test
    @Order(3)
    @MongoDBTest
    public void cleanupKeepsCollectionsFromClass() {
        assertThat(count("default_db", "person")).isZero();
        assertThat(count("default_db", "department")).isEqualTo(1);
        assertThat(count("product_db", "product")).isZero();
    }

    private long count(String db, String collection) {
        return client.getDatabase(db).getCollection(collection).countDocuments();
    }
}
