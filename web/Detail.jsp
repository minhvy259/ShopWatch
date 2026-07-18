<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <jsp:include page="includes/header.jsp"></jsp:include>
    <%@taglib prefix="c" uri="jakarta.tags.core" %>
        <%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>

            <div class="container my-5 pt-3">
                <c:choose>
                    <c:when test="${not empty detail}">
                        <div class="row g-5">
                            <!-- Categories Sidebar -->
                            <div class="col-md-3">
                                <h5 class="fw-bold mb-4 text-uppercase letter-spacing-1">Collections</h5>
                                <div class="list-group rounded-0 border-0 shadow-sm">
                                    <a href="home"
                                        class="list-group-item list-group-item-action border-0 py-3 ${empty detail.categoryId ? 'fw-bold bg-light' : ''}">All
                                        Products</a>
                                    <c:forEach items="${listC}" var="o">
                                        <a href="category?cid=${o.id}"
                                            class="list-group-item list-group-item-action border-0 py-3 ${detail.categoryId == o.id ? 'fw-bold bg-light' : ''}">${o.name}</a>
                                    </c:forEach>
                                </div>
                            </div>

                            <!-- Product Content -->
                            <div class="col-md-9">
                                <nav aria-label="breadcrumb" class="mb-5 border-bottom pb-3">
                                    <ol class="breadcrumb small text-uppercase">
                                        <li class="breadcrumb-item"><a href="home"
                                                class="text-muted text-decoration-none hover-dark">Home</a></li>
                                        <li class="breadcrumb-item"><a href="category?cid=${detail.categoryId}"
                                                class="text-muted text-decoration-none hover-dark">Category</a></li>
                                        <li class="breadcrumb-item active text-dark fw-bold" aria-current="page">
                                            ${detail.name}</li>
                                    </ol>
                                </nav>

                                <div class="row g-5">
                                    <!-- Product Image -->
                                    <div class="col-md-6 mb-4">
                                        <div class="card border-0 bg-white shadow-sm p-4 d-flex align-items-center justify-content-center"
                                            style="aspect-ratio: 1/1;">
                                            <img src="${detail.imageUrl}" class="img-fluid" alt="${detail.name}"
                                                style="max-height: 100%; object-fit: contain; transition: transform 0.3s;"
                                                onmouseover="this.style.transform='scale(1.1)'"
                                                onmouseout="this.style.transform='scale(1)'">
                                            <c:if test="${detail.originalPrice > detail.price}">
                                                <span class="badge-luxury">SALE</span>
                                            </c:if>
                                        </div>
                                    </div>

                                    <!-- Product Info -->
                                    <div class="col-md-6">
                                        <div class="ps-md-2">
                                            <span
                                                class="brand-name fs-6 mb-2 d-block text-muted fw-bold text-uppercase letter-spacing-1">${detail.brand}</span>
                                            <h1 class="display-5 fw-bold mb-4 text-dark" style="letter-spacing: -1px;">
                                                ${detail.name}</h1>

                                            <div class="price-box mb-4 pb-4 border-bottom">
                                                <span class="fs-2 fw-bold text-danger">
                                                    <fmt:formatNumber type="number" pattern="###,###"
                                                        value="${detail.price}" /> VND
                                                </span>
                                                <c:if test="${detail.originalPrice > detail.price}">
                                                    <span class="fs-5 text-muted text-decoration-line-through ms-3">
                                                        <fmt:formatNumber type="number" pattern="###,###"
                                                            value="${detail.originalPrice}" />
                                                    </span>
                                                </c:if>
                                            </div>

                                            <p class="text-secondary mb-5" style="line-height: 1.8;">
                                                ${detail.description}
                                            </p>

                                            <div class="row mb-5 g-4">
                                                <div class="col-6">
                                                    <div class="p-3 bg-light border-start border-dark border-3">
                                                        <small class="text-muted text-uppercase fw-bold d-block mb-1"
                                                            style="font-size: 0.7rem;">Movement</small>
                                                        <span class="fw-bold text-dark">${detail.machineType}</span>
                                                    </div>
                                                </div>
                                                <div class="col-6">
                                                    <div class="p-3 bg-light border-start border-dark border-3">
                                                        <small class="text-muted text-uppercase fw-bold d-block mb-1"
                                                            style="font-size: 0.7rem;">Material</small>
                                                        <span class="fw-bold text-dark">${detail.material}</span>
                                                    </div>
                                                </div>
                                            </div>

                                            <form action="cart" method="get" class="mb-5">
                                                <input type="hidden" name="action" value="add">
                                                <input type="hidden" name="pid" value="${detail.id}">

                                                <div class="d-flex gap-3">
                                                    <button type="submit"
                                                        class="btn btn-dark rounded-0 px-5 py-3 fw-bold flex-grow-1 letter-spacing-1"
                                                        style="transition: all 0.3s;"
                                                        onmouseover="this.classList.add('btn-danger'); this.classList.remove('btn-dark');"
                                                        onmouseout="this.classList.add('btn-dark'); this.classList.remove('btn-danger');">
                                                        ADD TO BAG
                                                    </button>
                                                </div>
                                            </form>

                                            <div class="p-4 border bg-white shadow-sm small">
                                                <div class="d-flex align-items-center mb-3">
                                                    <i class="fa-solid fa-gem text-dark fs-4 me-3"></i>
                                                    <div>
                                                        <strong class="text-uppercase d-block mb-1">Authenticity
                                                            Guaranteed</strong>
                                                        <span class="text-muted">100% original timepieces with worldwide
                                                            warranty.</span>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="text-center py-5 my-5">
                            <h1 class="display-1 fw-bold text-muted mb-4">404</h1>
                            <h2 class="text-dark mb-4">Product Not Found</h2>
                            <p class="text-muted mb-5">The timepiece you are looking for is currently unavailable or
                                does not exist.</p>
                            <a href="home" class="btn btn-dark rounded-0 px-5 py-3 fw-bold letter-spacing-1">EXPLORE
                                COLLECTION</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <jsp:include page="includes/footer.jsp"></jsp:include>