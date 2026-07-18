<jsp:include page="includes/header.jsp"></jsp:include>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container my-5 pt-3" style="min-height: 70vh;">
    <div class="d-flex justify-content-between align-items-center mb-5 border-bottom pb-3">
        <h1 class="display-6 fw-bold text-uppercase letter-spacing-1 mb-0">Product Management</h1>
        <a href="addProduct" class="btn btn-dark rounded-0 px-4 py-2 fw-bold">
            <i class="fa-solid fa-plus me-2"></i> ADD NEW PRODUCT
        </a>
    </div>

    <c:if test="${not empty success}">
        <div class="alert alert-success rounded-0 border-0 mb-4 shadow-sm">
            <i class="fa-solid fa-circle-check me-2"></i> ${success}
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger rounded-0 border-0 mb-4 shadow-sm">
            <i class="fa-solid fa-triangle-exclamation me-2"></i> ${error}
        </div>
    </c:if>

    <div class="table-responsive bg-white shadow-sm border">
        <table class="table table-hover align-middle mb-0">
            <thead class="bg-light text-uppercase small fw-bold text-muted">
                <tr>
                    <th class="py-3 px-4 border-0" style="width: 80px;">ID</th>
                    <th class="py-3 px-4 border-0" style="width: 100px;">Image</th>
                    <th class="py-3 px-4 border-0">Product Name / Brand</th>
                    <th class="py-3 px-4 border-0">Price</th>
                    <th class="py-3 px-4 border-0">Category</th>
                    <th class="py-3 px-4 border-0 text-end" style="width: 150px;">Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${products}" var="p">
                    <tr>
                        <td class="px-4 fw-bold text-muted">#${p.id}</td>
                        <td class="px-4">
                            <div class="bg-light p-1 d-flex align-items-center justify-content-center" style="width: 60px; height: 60px;">
                                <img src="${p.imageUrl}" alt="Product" class="img-fluid" style="max-height: 100%; object-fit: contain;">
                            </div>
                        </td>
                        <td class="px-4">
                            <div class="fw-bold mb-1">${p.name}</div>
                            <div class="small text-muted text-uppercase">${p.brand}</div>
                        </td>
                        <td class="px-4 fw-bold text-danger">
                            <fmt:formatNumber type="number" pattern="###,###" value="${p.price}" /> VND
                        </td>
                        <td class="px-4 text-muted">
                            ${p.categoryId == 1 ? 'Men' : (p.categoryId == 2 ? 'Women' : (p.categoryId == 3 ? 'Couple' : 'Accessories'))}
                        </td>
                        <td class="px-4 text-end">
                            <div class="btn-group">
                                <a href="editProduct?id=${p.id}" class="btn btn-sm btn-outline-dark rounded-0 px-3" title="Edit">
                                    <i class="fa-solid fa-pen"></i>
                                </a>
                                <a href="#" onclick="if(confirm('Are you sure you want to delete this product?')) window.location.href='deleteProduct?id=${p.id}';" class="btn btn-sm btn-outline-danger rounded-0 px-3" title="Delete">
                                    <i class="fa-solid fa-trash"></i>
                                </a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty products}">
                    <tr>
                        <td colspan="6" class="text-center py-5 text-muted">No products found in the database.</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <hr class="my-5">

    <div class="mb-5">
        <h2 class="display-6 fw-bold text-uppercase letter-spacing-1 mb-4">Newsletter Subscribers</h2>
        <div class="table-responsive bg-white shadow-sm border">
            <table class="table table-hover align-middle mb-0">
                <thead class="bg-light text-uppercase small fw-bold text-muted">
                    <tr>
                        <th class="py-3 px-4 border-0" style="width: 80px;">#</th>
                        <th class="py-3 px-4 border-0">Email Address</th>
                        <th class="py-3 px-4 border-0 text-end">Status</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${newsletters}" var="n" varStatus="status">
                        <tr>
                            <td class="px-4 fw-bold text-muted">${status.index + 1}</td>
                            <td class="px-4 fw-bold">${n.email}</td>
                            <td class="px-4 text-end">
                                <span class="badge bg-success rounded-pill px-3">Active Customer</span>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty newsletters}">
                        <tr>
                            <td colspan="3" class="text-center py-5 text-muted">No newsletter subscribers yet.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp"></jsp:include>
