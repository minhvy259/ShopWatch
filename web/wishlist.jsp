<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="includes/header.jsp"></jsp:include>

<div class="container my-5 pt-5 text-dark" style="min-height: 60vh;">
    <div class="d-flex justify-content-between align-items-center mb-5">
        <h1 class="display-6 fw-bold text-uppercase letter-spacing-2">My Favorites</h1>
        <a href="home" class="btn btn-outline-dark rounded-0 px-4">Continue Shopping</a>
    </div>

    <c:choose>
        <c:when test="${empty wishlist}">
            <div class="text-center py-5">
                <div class="mb-4">
                    <i class="fa-regular fa-heart display-1 text-muted opacity-25"></i>
                </div>
                <p class="text-muted mb-4 fs-5">You haven't added any products to your wishlist yet.</p>
                <a href="home" class="btn btn-dark rounded-0 px-5 py-3 fw-bold">DISCOVER PRODUCTS</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <c:forEach items="${wishlist}" var="w">
                    <c:set var="p" value="${w.product}" />
                    <div class="col-sm-6 col-md-4 col-lg-3 wishlist-item" id="wishlist-item-${p.id}">
                        <div class="card product-card d-flex flex-column h-100 position-relative">
                            <!-- Remove Button -->
                            <button class="btn btn-sm btn-link text-danger position-absolute top-0 end-0 m-2 z-3" 
                                    onclick="toggleWishlist(this, ${p.id}, true)" 
                                    title="Remove from wishlist">
                                <i class="fa-solid fa-xmark fs-5"></i>
                            </button>

                            <!-- Card Body -->
                            <div class="card-img-container">
                                <img src="${p.imageUrl}" class="card-img-top p-4" alt="${p.name}">
                            </div>
                            
                            <div class="card-body text-center p-4 d-flex flex-column">
                                <div class="brand-name">${p.brand}</div>
                                <h5 class="product-name text-truncate">${p.name}</h5>
                                
                                <div class="price-box mb-3">
                                    <span class="current-price">
                                        <fmt:formatNumber type="number" pattern="###,###" value="${p.price}" /> VND
                                    </span>
                                    <c:if test="${p.originalPrice > p.price}">
                                        <span class="old-price">
                                            <fmt:formatNumber type="number" pattern="###,###" value="${p.originalPrice}" />
                                        </span>
                                    </c:if>
                                </div>

                                <div class="product-action-footer d-flex gap-2 mt-auto">
                                     <a href="detail?pid=${p.id}" class="btn btn-light rounded-0 fw-bold small flex-fill">DETAIL</a>
                                     <a href="cart?action=add&pid=${p.id}" class="btn btn-dark rounded-0 fw-bold small flex-fill text-decoration-none text-center">BUY NOW</a>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<script>
    // Enhanced toggle for wishlist page to remove item from DOM
    const originalToggle = toggleWishlist;
    toggleWishlist = function(btn, productId, isWishlistPage) {
        fetch('toggleWishlist?productId=' + productId)
        .then(response => response.json())
        .then(data => {
            if (data.status === 'removed' && isWishlistPage) {
                const item = document.getElementById('wishlist-item-' + productId);
                item.style.opacity = '0';
                setTimeout(() => {
                    item.remove();
                    // Check if wishlist is empty
                    if (document.querySelectorAll('.wishlist-item').length === 0) {
                        location.reload(); // Show empty message
                    }
                }, 300);
            } else {
                originalToggle(btn, productId);
            }
        })
        .catch(error => console.error('Error:', error));
    };
</script>

<jsp:include page="includes/footer.jsp"></jsp:include>
