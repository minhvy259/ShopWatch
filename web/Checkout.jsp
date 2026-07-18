<jsp:include page="includes/header.jsp"></jsp:include>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container my-5 pt-5 text-dark" style="min-height: 50vh;">
    <h1 class="display-6 fw-bold mb-5 text-uppercase letter-spacing-2">Checkout</h1>
    
    <c:if test="${not empty success}">
        <div class="alert alert-success rounded-0 border-0 mb-5 p-4 text-center shadow-sm" role="alert">
            <h4 class="alert-heading fw-bold mb-3"><i class="fa-solid fa-circle-check text-success me-2"></i> ${success}</h4>
            <p class="mb-0">Thank you for shopping with ShopWatch. We will process your delivery shortly.</p>
            <hr>
            <a href="home" class="btn btn-outline-dark rounded-0 fw-bold px-4 py-2 mt-2">BACK TO HOME</a>
        </div>
    </c:if>

    <c:if test="${empty success}">
        <div class="row g-5">
            <!-- Checkout Form -->
            <div class="col-lg-7">
                <h4 class="fw-bold mb-4 text-uppercase">Delivery Details</h4>
                <div class="bg-light p-4 p-md-5">
                    <form action="checkout" method="post">
                        <div class="mb-4">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Full Name</label>
                            <input type="text" class="form-control rounded-0 border-dark py-3" value="${sessionScope.acc.username}" readonly>
                        </div>
                        <div class="mb-4">
                            <label for="phone" class="small fw-bold text-uppercase text-muted mb-2">Phone Number</label>
                            <input type="text" class="form-control rounded-0 border-dark py-3" id="phone" name="phone" required placeholder="Enter your contact number">
                        </div>
                        <div class="mb-5">
                            <label for="address" class="small fw-bold text-uppercase text-muted mb-2">Shipping Address</label>
                            <textarea class="form-control rounded-0 border-dark py-3" id="address" name="address" rows="3" required placeholder="Enter your full delivery address"></textarea>
                        </div>
                        <div class="mb-5">
                            <label class="small fw-bold text-uppercase text-muted mb-3 d-block">Payment Method</label>
                            
                            <!-- COD Option -->
                            <div class="form-check custom-radio mb-3 p-3 border border-dark rounded-0 d-flex align-items-center">
                                <input class="form-check-input me-3 ms-1" type="radio" name="paymentType" id="paymentCod" value="cod" checked style="transform: scale(1.2);">
                                <label class="form-check-label w-100 d-flex justify-content-between align-items-center cursor-pointer" for="paymentCod" style="cursor:pointer;">
                                    <div>
                                        <span class="fw-bold d-block">Cash on Delivery (COD)</span>
                                        <small class="text-muted">Pay when you receive the order.</small>
                                    </div>
                                    <i class="fa-solid fa-money-bill-wave fs-4 text-success"></i>
                                </label>
                            </div>
                            
                            <!-- QR Code / Transfer Option -->
                            <div class="form-check custom-radio p-3 border border-dark rounded-0 d-flex align-items-center bg-light">
                                <input class="form-check-input me-3 ms-1" type="radio" name="paymentType" id="paymentQr" value="qr" style="transform: scale(1.2);">
                                <label class="form-check-label w-100 d-flex justify-content-between align-items-center cursor-pointer" for="paymentQr" style="cursor:pointer;">
                                    <div>
                                        <span class="fw-bold d-block">Bank Transfer (QR Code)</span>
                                        <small class="text-muted">Fast & secure via VietQR.</small>
                                    </div>
                                    <i class="fa-solid fa-qrcode fs-4" style="color: #667eea;"></i>
                                </label>
                            </div>
                        </div>
                        <button type="submit" class="btn btn-dark rounded-0 py-3 fw-bold letter-spacing-1 w-100">CONFIRM & PLACE ORDER</button>
                    </form>
                </div>
            </div>

            <!-- Order Summary -->
            <div class="col-lg-5">
                <div class="bg-white border p-4 p-md-5">
                    <h4 class="fw-bold mb-4 text-uppercase">Order Summary</h4>
                    <c:forEach items="${sessionScope.cart.items}" var="i">
                        <div class="d-flex justify-content-between align-items-center mb-3 pb-3 border-bottom">
                            <div class="d-flex align-items-center">
                                <span class="text-muted me-2">${i.quantity}x</span>
                                <span class="fw-bold text-truncate" style="max-width: 200px;">${i.product.name}</span>
                            </div>
                            <span class="text-muted"><fmt:formatNumber type="number" pattern="###,###" value="${i.quantity * i.price}" /></span>
                        </div>
                    </c:forEach>
                    
                    <div class="d-flex justify-content-between mt-4 mb-3">
                        <span class="text-muted">Subtotal (Original)</span>
                        <span class="text-decoration-line-through text-muted"><fmt:formatNumber type="number" pattern="###,###" value="${sessionScope.cart.totalOriginalMoney}" /> VND</span>
                    </div>
                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Automatic Savings</span>
                        <span class="fw-bold text-success">- <fmt:formatNumber type="number" pattern="###,###" value="${sessionScope.cart.totalOriginalMoney - sessionScope.cart.totalMoney - sessionScope.cart.additionalDiscount}" /> VND</span>
                    </div>
                    <c:if test="${sessionScope.cart.additionalDiscount > 0}">
                        <div class="d-flex justify-content-between mb-3">
                            <span class="text-muted">Coupon (${sessionScope.cart.couponCode})</span>
                            <span class="fw-bold text-danger">- <fmt:formatNumber type="number" pattern="###,###" value="${sessionScope.cart.additionalDiscount}" /> VND</span>
                        </div>
                    </c:if>
                    <div class="d-flex justify-content-between mb-4">
                        <span class="text-muted">Shipping</span>
                        <span class="fw-bold text-success">Complimentary</span>
                    </div>

                    <hr class="my-4">

                    <!-- Promo Code Input -->
                    <form action="cart" method="get" class="mb-4">
                        <input type="hidden" name="action" value="applyCoupon">
                        <input type="hidden" name="ref" value="checkout">
                        <label class="small fw-bold text-uppercase text-muted mb-2">Promo Code</label>
                        <div class="input-group">
                            <input type="text" name="couponCode" class="form-control rounded-0 border-dark" placeholder="Enter code..." value="${sessionScope.cart.couponCode}">
                            <button type="submit" class="btn btn-dark rounded-0 px-3 fw-bold">APPLY</button>
                        </div>
                        <c:if test="${not empty sessionScope.couponError}">
                            <div class="text-danger small mt-1 fw-bold">${sessionScope.couponError}</div>
                            <c:remove var="couponError" scope="session"/>
                        </c:if>
                    </form>
                    
                    <div class="d-flex justify-content-between border-top pt-4">
                        <span class="fs-5 fw-bold">Total</span>
                        <span class="fs-4 fw-bold text-danger"><fmt:formatNumber type="number" pattern="###,###" value="${sessionScope.cart.totalMoney}" /> VND</span>
                    </div>
                </div>
            </div>
        </div>
    </c:if>
</div>

<jsp:include page="includes/footer.jsp"></jsp:include>
