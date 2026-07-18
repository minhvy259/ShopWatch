<jsp:include page="includes/header.jsp"></jsp:include>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container my-5 pt-5 text-dark" style="min-height: 60vh;">
    <h1 class="display-6 fw-bold mb-5 text-uppercase letter-spacing-2">Your Shopping Bag</h1>

    <c:choose>
        <c:when test="${empty items}">
            <div class="text-center py-5">
                <p class="text-muted mb-4 fs-5">Your bag is currently empty.</p>
                <a href="home" class="btn btn-dark rounded-0 px-5 py-3 fw-bold">START SHOPPING</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-5">
                <!-- Cart Items -->
                <div class="col-lg-8">
                    <div class="table-responsive">
                        <table class="table align-middle">
                            <thead class="text-uppercase small fw-bold text-muted border-top-0">
                                <tr>
                                    <th class="border-0 px-0 pb-3" style="width: 50%">Product</th>
                                    <th class="border-0 pb-3 text-center" style="width: 20%">Quantity</th>
                                    <th class="border-0 pb-3 text-end" style="width: 30%">Total</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${items}" var="i">
                                    <tr class="border-bottom">
                                        <td class="py-4 px-0">
                                            <div class="d-flex align-items-center">
                                                <div class="bg-light p-2 me-3" style="width: 100px;">
                                                    <img src="${i.product.imageUrl}" alt="${i.product.name}" class="img-fluid">
                                                </div>
                                                <div>
                                                    <div class="brand-name small">${i.product.brand}</div>
                                                    <h6 class="fw-bold mb-1">${i.product.name}</h6>
                                                    <a href="cart?action=remove&pid=${i.product.id}" class="text-muted small text-decoration-underline">Remove</a>
                                                </div>
                                            </div>
                                        </td>
                                        <td class="py-4 text-center">
                                            <div class="d-inline-flex border border-dark rounded-0">
                                                <a href="cart?action=update&pid=${i.product.id}&quantity=${i.quantity - 1}" class="btn btn-sm px-3 py-2 border-0"><i class="fa-solid fa-minus"></i></a>
                                                <span class="px-3 py-2 fw-bold">${i.quantity}</span>
                                                <a href="cart?action=update&pid=${i.product.id}&quantity=${i.quantity + 1}" class="btn btn-sm px-3 py-2 border-0"><i class="fa-solid fa-plus"></i></a>
                                            </div>
                                        </td>
                                        <td class="py-4 text-end fw-bold">
                                            <fmt:formatNumber type="number" pattern="###,###" value="${i.quantity * i.price}" /> VND
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>

                <!-- Summary -->
                <div class="col-lg-4">
                    <div class="bg-light p-4 p-md-5">
                        <h4 class="fw-bold mb-4 text-uppercase">Summary</h4>
                        
                        <div class="d-flex justify-content-between mb-3">
                            <span class="text-muted">Subtotal (Original)</span>
                            <span class="text-decoration-line-through text-muted"><fmt:formatNumber type="number" pattern="###,###" value="${sessionScope.cart.totalOriginalMoney}" /> VND</span>
                        </div>
                        
                        <div class="d-flex justify-content-between mb-3">
                            <span class="text-muted">Automatic Savings</span>
                            <span class="fw-bold text-success">- <fmt:formatNumber type="number" pattern="###,###" value="${sessionScope.cart.totalOriginalMoney - sessionScope.cart.totalMoney - sessionScope.cart.additionalDiscount}" /> VND</span>
                        </div>

                        <c:if test="${sessionScope.cart.additionalDiscount > 0}">
                            <div class="d-flex justify-content-between mb-3">
                                <span class="text-muted">Coupon Discount (${sessionScope.cart.couponCode})</span>
                                <span class="fw-bold text-danger">- <fmt:formatNumber type="number" pattern="###,###" value="${sessionScope.cart.additionalDiscount}" /> VND</span>
                            </div>
                        </c:if>

                        <div class="d-flex justify-content-between mb-3">
                            <span class="text-muted">Shipping</span>
                            <span class="fw-bold text-success">Complimentary</span>
                        </div>

                        <hr class="my-4">

                        <!-- Promo Code Input -->
                        <form action="cart" method="get" class="mb-4">
                            <input type="hidden" name="action" value="applyCoupon">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Promo Code</label>
                            <div class="input-group">
                                <input type="text" name="couponCode" class="form-control rounded-0 border-dark" placeholder="Enter code..." value="${sessionScope.cart.couponCode}">
                                <button type="submit" class="btn btn-dark rounded-0 px-3 fw-bold">APPLY</button>
                            </div>
                            <c:if test="${not empty couponError}">
                                <div class="text-danger small mt-1 fw-bold">${couponError}</div>
                            </c:if>
                        </form>

                        <div class="d-flex justify-content-between mb-5">
                            <span class="fs-5 fw-bold">Total Amount</span>
                            <span class="fs-5 fw-bold text-danger"><fmt:formatNumber type="number" pattern="###,###" value="${sessionScope.cart.totalMoney}" /> VND</span>
                        </div>
                        
                        <a href="checkout" class="btn-checkout-primary fw-bold mb-3 text-center text-decoration-none d-block">PROCEED TO CHECKOUT</a>
                        <a href="home" class="btn-checkout-secondary fw-bold small text-center text-decoration-none d-block">CONTINUE SHOPPING</a>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="includes/footer.jsp"></jsp:include>

