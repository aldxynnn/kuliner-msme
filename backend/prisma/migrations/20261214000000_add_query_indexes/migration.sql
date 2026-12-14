-- Additive query-performance indexes (safe & idempotent on existing databases)
CREATE INDEX IF NOT EXISTS "Product_categoryId_sortOrder_idx" ON "Product"("categoryId", "sortOrder");
CREATE INDEX IF NOT EXISTS "Order_orderStatus_idx" ON "Order"("orderStatus");
CREATE INDEX IF NOT EXISTS "Order_paymentStatus_createdAt_idx" ON "Order"("paymentStatus", "createdAt");
CREATE INDEX IF NOT EXISTS "Order_createdAt_idx" ON "Order"("createdAt");
CREATE INDEX IF NOT EXISTS "Order_tableId_idx" ON "Order"("tableId");
CREATE INDEX IF NOT EXISTS "OrderDetail_orderId_idx" ON "OrderDetail"("orderId");
CREATE INDEX IF NOT EXISTS "Payment_orderId_idx" ON "Payment"("orderId");
CREATE INDEX IF NOT EXISTS "Payment_status_confirmedAt_idx" ON "Payment"("status", "confirmedAt");
CREATE INDEX IF NOT EXISTS "Expense_date_idx" ON "Expense"("date");
