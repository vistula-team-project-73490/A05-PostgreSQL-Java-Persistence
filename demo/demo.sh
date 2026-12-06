#!/usr/bin/env bash
# Runs the live-demo requests with curl. Usage:  ./demo.sh [step]   (no step = all)
# Requires the application running on http://localhost:8080 (mvn spring-boot:run).
API=http://localhost:8080/api
JSON='Content-Type: application/json'
show() { echo; echo "=== $1 ==="; }
call() { curl -s -w '\n[HTTP %{http_code}]\n' "$@"; }

step() {
  case "$1" in
    crud)
      show "Products page (Spring Data paging)";   call "$API/products?size=3"
      show "Order 1 with items (EntityGraph)";     call "$API/orders/1" ;;
    order)
      show "Place an order - 201";                 call -X POST "$API/orders" -H "$JSON" \
            -d '{"customerId":1,"items":[{"productId":1,"quantity":1},{"productId":2,"quantity":2}]}'
      show "Out of stock - 409 and rollback";      call -X POST "$API/orders" -H "$JSON" \
            -d '{"customerId":1,"items":[{"productId":3,"quantity":1},{"productId":4,"quantity":999999}]}'
      show "Stock of product 3 is unchanged";      call "$API/products/3"
      show "Validation error - 400";               call -X POST "$API/orders" -H "$JSON" -d '{"customerId":1,"items":[]}' ;;
    nplus1)
      show "N+1 vs JOIN FETCH";                    call "$API/demo/n-plus-one?customerId=1" ;;
    locking)
      v=$(curl -s "$API/products/5" | sed -E 's/.*"version":([0-9]+).*/\1/')
      show "Change price with version $v - 200";   call -X PUT "$API/products/5/price" -H "$JSON" -d "{\"price\":2999.00,\"version\":$v}"
      show "Same old version again - 409";         call -X PUT "$API/products/5/price" -H "$JSON" -d "{\"price\":1.00,\"version\":$v}" ;;
    reports)
      show "Revenue by category (CTE + window)";   call "$API/reports/revenue-by-category"
      show "Top customers (RANK OVER PARTITION)";  call "$API/reports/top-customers?limit=5" ;;
    batch)
      show "JDBC batch vs JPA saveAll";            call -X POST "$API/demo/batch?rows=5000" ;;
    *) echo "unknown step: $1"; exit 1 ;;
  esac
}

if [ $# -eq 0 ]; then for s in crud order nplus1 locking reports batch; do step "$s"; done; else step "$1"; fi
