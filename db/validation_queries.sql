-- OpenCart DB validation checks (MySQL / MariaDB, default table prefix oc_).
-- Each check is a post-condition: perform the UI/API step first, set the variables below, then run.
-- Output: one row per check -> tc | result (PASS / FAIL). Read-only except the SET statements.
-- If your prefix is not oc_, find/replace "oc_". Verify tables first with: SHOW TABLES LIKE 'oc_customer';
-- Source of table/column names: OpenCart 4.0.2.3 upload/system/helper/db_schema.php

-- ---- variables: edit to match the data you created ----------------------------------------
SET @email='ahmed.test@example.com', @firstname='Ahmed', @lastname='Test', @telephone='0123456789';
SET @plain_password='Passw0rd!', @new_firstname='Ahmed2', @new_telephone='0111111111';
SET @address_1='12 Test Street', @city='Cairo';
SET @model='TEST-001', @product_id=40, @expected_price=199.99;
SET @session_id='replace-with-OCSESSID-cookie', @qty=1, @new_qty=3;
SET @order_id=1, @new_status=2;

-- DB-01: Verify Admin Add Product Creates All Required Rows
SELECT 'DB-01' AS tc, IF((SELECT COUNT(*) FROM oc_product p JOIN oc_product_description d ON d.product_id=p.product_id AND d.language_id=1 JOIN oc_product_to_store s ON s.product_id=p.product_id AND s.store_id=0 WHERE p.model=@model)=1,'PASS','FAIL') AS result;

-- DB-02: Verify Admin Edit Price Updates The Product Row
SELECT 'DB-02' AS tc, IF((SELECT COUNT(*) FROM oc_product WHERE product_id=@product_id AND price=@expected_price AND date_modified>@before_modified)=1,'PASS','FAIL') AS result;

-- DB-03: Verify Deleting A Product Leaves No Orphan Rows
SELECT 'DB-03' AS tc, IF((SELECT (SELECT COUNT(*) FROM oc_product WHERE product_id=@product_id)+(SELECT COUNT(*) FROM oc_product_description WHERE product_id=@product_id)+(SELECT COUNT(*) FROM oc_product_to_store WHERE product_id=@product_id)+(SELECT COUNT(*) FROM oc_product_to_category WHERE product_id=@product_id)+(SELECT COUNT(*) FROM oc_product_image WHERE product_id=@product_id))=0,'PASS','FAIL') AS result;

-- DB-04: Verify Setting Stock To Zero Is Stored
SELECT 'DB-04' AS tc, IF((SELECT COUNT(*) FROM oc_product WHERE product_id=@product_id AND quantity=0)=1,'PASS','FAIL') AS result;

-- DB-05: Verify Product Data Quality Invariants
SELECT 'DB-05' AS tc, IF((SELECT COUNT(*) FROM oc_product WHERE price<0)=0 AND (SELECT COUNT(*) FROM oc_product p LEFT JOIN oc_product_description d ON d.product_id=p.product_id AND d.language_id=1 WHERE d.product_id IS NULL)=0,'PASS','FAIL') AS result;

-- DB-06: Verify Registration Creates A Correct Customer Row
SELECT 'DB-06' AS tc, IF((SELECT COUNT(*) FROM oc_customer WHERE email=@email AND firstname=@firstname AND lastname=@lastname AND telephone=@telephone AND status=1 AND date_added IS NOT NULL)=1,'PASS','FAIL') AS result;

-- DB-07: Verify Passwords Are Stored Hashed
SELECT 'DB-07' AS tc, IF((SELECT COUNT(*) FROM oc_customer WHERE email=@email AND password<>@plain_password AND password LIKE '$2y$%' AND CHAR_LENGTH(password)=60)=1,'PASS','FAIL') AS result;

-- DB-08: Verify No Duplicate Customer Emails Exist
SELECT 'DB-08' AS tc, IF((SELECT COUNT(*) FROM (SELECT LOWER(email) FROM oc_customer GROUP BY LOWER(email) HAVING COUNT(*)>1) d)=0,'PASS','FAIL') AS result;

-- DB-09: Verify Newsletter Opt-In Is Stored
SELECT 'DB-09' AS tc, IF((SELECT COUNT(*) FROM oc_customer WHERE email=@email AND newsletter=1)=1,'PASS','FAIL') AS result;

-- DB-10: Verify Account Edit Updates The Customer Row
SELECT 'DB-10' AS tc, IF((SELECT COUNT(*) FROM oc_customer WHERE email=@email AND firstname=@new_firstname AND telephone=@new_telephone)=1,'PASS','FAIL') AS result;

-- DB-11: Verify Password Change Replaces The Hash
SELECT 'DB-11' AS tc, IF((SELECT COUNT(*) FROM oc_customer WHERE email=@email AND password<>@old_hash AND password LIKE '$2y$%')=1,'PASS','FAIL') AS result;

-- DB-12: Verify Adding An Address Creates A Linked Row
SELECT 'DB-12' AS tc, IF((SELECT COUNT(*) FROM oc_address a JOIN oc_customer c ON c.customer_id=a.customer_id WHERE c.email=@email AND a.address_1=@address_1 AND a.city=@city)=1,'PASS','FAIL') AS result;

-- DB-13: Verify At Most One Default Address Per Customer
SELECT 'DB-13' AS tc, IF((SELECT COUNT(*) FROM (SELECT customer_id FROM oc_address WHERE `default`=1 GROUP BY customer_id HAVING COUNT(*)>1) x)=0,'PASS','FAIL') AS result;

-- DB-14: Verify Add To Cart Creates A Cart Row
SELECT 'DB-14' AS tc, IF((SELECT COUNT(*) FROM oc_cart WHERE session_id=@session_id AND product_id=@product_id AND quantity=@qty)=1,'PASS','FAIL') AS result;

-- DB-15: Verify Cart Quantity Update Is Stored
SELECT 'DB-15' AS tc, IF((SELECT COUNT(*) FROM oc_cart WHERE session_id=@session_id AND product_id=@product_id AND quantity=@new_qty)=1,'PASS','FAIL') AS result;

-- DB-16: Verify Removing A Cart Line Deletes The Row
SELECT 'DB-16' AS tc, IF((SELECT COUNT(*) FROM oc_cart WHERE session_id=@session_id AND product_id=@product_id)=0,'PASS','FAIL') AS result;

-- DB-17: Verify A Guest Cart Is Assigned To The Customer At Login
SELECT 'DB-17' AS tc, IF((SELECT COUNT(*) FROM oc_cart WHERE product_id=@product_id AND customer_id=(SELECT customer_id FROM oc_customer WHERE email=@email))>=1,'PASS','FAIL') AS result;

-- DB-18: Verify Wishlist Add Stores One Row Even When Added Twice
SELECT 'DB-18' AS tc, IF((SELECT COUNT(*) FROM oc_customer_wishlist w JOIN oc_customer c ON c.customer_id=w.customer_id WHERE c.email=@email AND w.product_id=@product_id)=1,'PASS','FAIL') AS result;

-- DB-19: Verify A Placed Order Creates A Correct Order Row
SELECT 'DB-19' AS tc, IF((SELECT COUNT(*) FROM oc_order WHERE order_id=@order_id AND email=@email AND order_status_id>0 AND total>0)=1,'PASS','FAIL') AS result;

-- DB-20: Verify Order Lines Match Quantity And Price
SELECT 'DB-20' AS tc, IF((SELECT COUNT(*) FROM oc_order_product WHERE order_id=@order_id)>0 AND (SELECT COUNT(*) FROM oc_order_product WHERE order_id=@order_id AND ABS(total-price*quantity)>0.0001)=0,'PASS','FAIL') AS result;

-- DB-21: Verify The Order Total Equals The Total Line
SELECT 'DB-21' AS tc, IF((SELECT COUNT(*) FROM oc_order o JOIN oc_order_total t ON t.order_id=o.order_id AND t.code='total' WHERE o.order_id=@order_id AND ABS(o.total-t.value)<0.01)=1,'PASS','FAIL') AS result;

-- DB-22: Verify An Admin Status Update Adds History And Updates The Order
SELECT 'DB-22' AS tc, IF((SELECT COUNT(*) FROM oc_order_history WHERE order_id=@order_id AND order_status_id=@new_status)>=1 AND (SELECT order_status_id FROM oc_order WHERE order_id=@order_id)=@new_status,'PASS','FAIL') AS result;

-- DB-23: Verify No Orphan Order Child Rows
SELECT 'DB-23' AS tc, IF((SELECT (SELECT COUNT(*) FROM oc_order_product op LEFT JOIN oc_order o ON o.order_id=op.order_id WHERE o.order_id IS NULL)+(SELECT COUNT(*) FROM oc_order_total ot LEFT JOIN oc_order o ON o.order_id=ot.order_id WHERE o.order_id IS NULL)+(SELECT COUNT(*) FROM oc_order_history oh LEFT JOIN oc_order o ON o.order_id=oh.order_id WHERE o.order_id IS NULL))=0,'PASS','FAIL') AS result;

-- DB-24: Verify The Cart Is Cleared After A Successful Order
SELECT 'DB-24' AS tc, IF((SELECT COUNT(*) FROM oc_cart WHERE session_id=@session_id)=0,'PASS','FAIL') AS result;

-- DB-08 (info): does the database itself enforce unique emails?
SELECT 'DB-08 info' AS tc, IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='oc_customer' AND column_name='email' AND non_unique=0)>0,'UNIQUE INDEX EXISTS','NO UNIQUE INDEX - uniqueness is application-level only') AS result;
