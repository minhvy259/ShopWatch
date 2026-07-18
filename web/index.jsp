<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="includes/header.jsp"></jsp:include>

<!-- Hero Section -->
<section class="hero-section">
    <div class="hero-overlay"></div>
    <div class="hero-content">
        <h1 class="display-1">Precision & Luxury</h1>
        <p class="lead mb-4">Discover our exclusive collection of world-class timepieces.</p>
        <a href="#products" class="btn btn-outline-light rounded-0 px-5 py-3 fw-bold">SHOP COLLECTION</a>
    </div>
</section>

<div class="container my-5" id="products">
    <style>
        .sort-pill {
            background: #f1f3f5;
            border: 1px solid #dee2e6;
            color: #666;
            font-size: 0.85rem;
            font-weight: 500;
            padding: 4px 12px;
            border-radius: 50px;
            transition: 0.3s;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
        }
        .sort-pill:hover {
            background: #e9ecef;
            color: #000;
        }
        .sort-pill.active {
            background: #0d6efd;
            border-color: #0d6efd;
            color: #fff;
        }
    </style>

    <!-- Quick Filters -->
    <div class="text-center mb-5">
        <h2 class="navbar-brand mb-4">Quick Filters</h2>
        <div class="d-flex flex-wrap justify-content-center mb-3">
            <button class="filter-btn active" data-filter="all">All Products</button>
        </div>
        <div class="d-flex flex-wrap justify-content-center gap-2 mb-4">
            <button class="filter-btn" data-filter="machine" data-value="Mechanical">Mechanical</button>
            <button class="filter-btn" data-filter="machine" data-value="Quartz">Quartz</button>
            <button class="filter-btn" data-filter="material" data-value="Leather">Leather</button>
            <button class="filter-btn" data-filter="material" data-value="Metal">Metal</button>
        </div>
        
        <!-- Subtle Sort Options -->
        <div class="d-flex flex-wrap justify-content-center gap-2">
            <c:set var="baseUrl" value="${cid > 0 ? 'category?cid=' : 'home?'}" />
            <c:set var="cidParam" value="${cid > 0 ? '&cid=' : ''}${cid > 0 ? cid : ''}" />
            
            <a href="${cid > 0 ? 'category?cid=' : 'home?'}cid=${cid}&sort=featured" class="sort-pill ${sort == 'featured' ? 'active' : ''}">
                <i class="fa-solid fa-certificate me-1"></i> Nổi bật
            </a>
            <a href="${cid > 0 ? 'category?cid=' : 'home?'}cid=${cid}&sort=best_seller" class="sort-pill ${sort == 'best_seller' ? 'active' : ''}">
                <i class="fa-solid fa-award me-1"></i> Bán Chạy
            </a>
            <a href="${cid > 0 ? 'category?cid=' : 'home?'}cid=${cid}&sort=big_sale" class="sort-pill ${sort == 'big_sale' ? 'active' : ''}">
                <i class="fa-solid fa-percent me-1"></i> SALE LỚN
            </a>
            <a href="${cid > 0 ? 'category?cid=' : 'home?'}cid=${cid}&sort=price_desc" class="sort-pill ${sort == 'price_desc' ? 'active' : ''}">
                <i class="fa-solid fa-arrow-down-short-wide me-1"></i> Giá giảm dần
            </a>
            <a href="${cid > 0 ? 'category?cid=' : 'home?'}cid=${cid}&sort=price_asc" class="sort-pill ${sort == 'price_asc' ? 'active' : ''}">
                <i class="fa-solid fa-arrow-up-wide-short me-1"></i> Giá tăng dần
            </a>
        </div>
    </div>

    <!-- Product Grid -->
    <div class="row g-4 mb-5">
        <c:forEach items="${listP}" var="p">
            <div class="col-sm-6 col-md-4 col-lg-3">
                <div class="card product-card d-flex flex-column" 
                     data-category-id="${p.categoryId}"
                     data-machine="${p.machineType}"
                     data-material="${p.material}">
                    <!-- Badges -->
                    <c:if test="${p.originalPrice > p.price}">
                        <span class="badge-luxury">SALE ${p.discountPercentage}% OFF</span>
                    </c:if>
                    <c:if test="${p.id % 2 == 0}">
                        <span class="badge-luxury bg-dark" style="top: 50px;">HOT</span>
                    </c:if>

                    <!-- Admin Shortcuts -->
                    <c:if test="${sessionScope.acc.admin}">
                        <div class="admin-shortcuts">
                            <a href="editProduct?id=${p.id}" class="admin-btn" title="Edit Product"><i class="fa-solid fa-pen"></i></a>
                            <a href="#" onclick="if(confirm('Delete this product?')) window.location.href='deleteProduct?id=${p.id}';" class="admin-btn btn-delete" title="Delete Product"><i class="fa-solid fa-trash"></i></a>
                        </div>
                    </c:if>

                    <!-- Card Body -->
                    <div class="card-img-container position-relative">
                        <img src="${p.imageUrl}" class="card-img-top p-4" alt="${p.name}">
                        <div class="position-absolute top-0 end-0 m-3 z-3">
                            <button class="wishlist-btn border-0 bg-transparent p-0" 
                                    onclick="toggleWishlist(this, ${p.id})" 
                                    title="Add to Wishlist">
                                <i class="fa-${wishlistIds.contains(p.id) ? 'solid' : 'regular'} fa-heart fs-4 ${wishlistIds.contains(p.id) ? 'text-danger' : 'text-muted'}"></i>
                            </button>
                        </div>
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

                        <!-- Comparison Link -->
                        <div class="mt-2 border-top pt-2">
                            <a href="javascript:void(0)" 
                               class="text-primary small text-decoration-none fw-bold d-flex align-items-center justify-content-center gap-1"
                               onclick="toggleCompare(this, ${p.id})">
                                <i class="fa-solid fa-circle-plus"></i> So sánh
                            </a>
                        </div>

                        <div class="product-action-footer d-flex gap-2 mt-3">
                             <a href="detail?pid=${p.id}" class="btn btn-light rounded-0 fw-bold small flex-fill">DETAIL</a>
                             <a href="cart?action=add&pid=${p.id}" class="btn btn-dark rounded-0 fw-bold small flex-fill text-decoration-none text-center">BUY NOW</a>
                        </div>
                    </div>
                </div>
            </div>
        </c:forEach>
        
        <c:if test="${empty listP}">
            <div class="col-12 text-center py-5">
                <h3 class="text-muted">Currently, no products are available.</h3>
            </div>
        </c:if>
    </div>

    <!-- Pagination -->
    <nav aria-label="Page navigation" class="mt-5">
        <ul class="pagination justify-content-center">
            <li class="page-item ${index == 1 ? 'disabled' : ''}">
                <a class="page-link rounded-0 border-dark text-dark" href="${cid > 0 ? 'category?cid=' : 'home?'}cid=${cid}&sort=${sort}&index=${index - 1}" aria-label="Previous">
                    <span aria-hidden="true">&laquo;</span>
                </a>
            </li>
            <c:forEach begin="1" end="${endP}" var="i">
                <li class="page-item ${index == i ? 'active' : ''}">
                    <a class="page-link rounded-0 border-dark ${index == i ? 'bg-dark text-white' : 'text-dark'}" href="${cid > 0 ? 'category?cid=' : 'home?'}cid=${cid}&sort=${sort}&index=${i}">${i}</a>
                </li>
            </c:forEach>
            <li class="page-item ${index == endP ? 'disabled' : ''}">
                <a class="page-link rounded-0 border-dark text-dark" href="${cid > 0 ? 'category?cid=' : 'home?'}cid=${cid}&sort=${sort}&index=${index + 1}" aria-label="Next">
                    <span aria-hidden="true">&raquo;</span>
                </a>
            </li>
        </ul>
    </nav>
</div>

<style>
    /* Pagination Dark Mode Styling */
    body.dark-mode .page-link {
        background-color: var(--bg-white);
        border-color: rgba(255, 255, 255, 0.2) !important;
        color: var(--text-main) !important;
    }
    body.dark-mode .page-item.active .page-link {
        background-color: var(--accent-color) !important;
        border-color: var(--accent-color) !important;
        color: white !important;
    }
    body.dark-mode .page-item.disabled .page-link {
        background-color: #1e1e1e;
        opacity: 0.5;
    }
</style>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        const filterButtons = document.querySelectorAll('.filter-btn');
        const productCards = document.querySelectorAll('.product-card');

        filterButtons.forEach(btn => {
            btn.addEventListener('click', () => {
                filterButtons.forEach(b => b.classList.remove('active'));
                btn.classList.add('active');

                const filterType = btn.dataset.filter || 'all';
                const value = btn.dataset.value;

                productCards.forEach(card => {
                    const col = card.closest('.col-sm-6, .col-md-4, .col-lg-3') || card.parentElement;

                    if (filterType === 'all') {
                        col.style.display = '';
                        return;
                    }

                    const cardMachine = card.dataset.machine;
                    const cardMaterial = card.dataset.material;

                    if (filterType === 'machine') {
                        col.style.display = (cardMachine === value) ? '' : 'none';
                    } else if (filterType === 'material') {
                        col.style.display = (cardMaterial === value) ? '' : 'none';
                    } else {
                        col.style.display = '';
                    }
                });
            });
        });
    });
</script>

<jsp:include page="includes/footer.jsp"></jsp:include>
