<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="includes/header.jsp"></jsp:include>

<div class="container my-5 pt-5 text-dark" style="min-height: 80vh;">
    <div class="d-flex justify-content-between align-items-center mb-5">
        <h1 class="display-6 fw-bold text-uppercase letter-spacing-2">Product Comparison</h1>
        <c:if test="${not empty compareList}">
            <button class="btn btn-outline-danger rounded-0 px-4" onclick="clearCompare()">Clear All</button>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty compareList}">
            <div class="text-center py-5">
                <div class="mb-4">
                    <i class="fa-solid fa-arrows-left-right display-1 text-muted opacity-25"></i>
                </div>
                <p class="text-muted mb-4 fs-5">Your comparison list is empty.</p>
                <a href="home" class="btn btn-dark rounded-0 px-5 py-3 fw-bold">BROWSE WATCHES</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-bordered text-center align-middle comparison-table" style="min-width: 800px; border: 2px solid #000;">
                    <thead class="table-light">
                        <tr>
                            <th style="width: 200px; background: #f8f9fa;" class="text-uppercase small fw-bold">Feature</th>
                            <c:forEach items="${compareList}" var="p">
                                <th class="position-relative p-4" style="min-width: 200px;">
                                    <button class="btn btn-link text-danger position-absolute top-0 end-0 m-2 mt-1" 
                                            onclick="removeFromCompare(${p.id})" title="Remove">
                                        <i class="fa-solid fa-xmark"></i>
                                    </button>
                                    <img src="${p.imageUrl}" class="img-fluid mb-3" style="max-height: 150px;" alt="${p.name}">
                                    <h6 class="fw-bold mb-0">${p.name}</h6>
                                    <div class="small text-muted mb-2">${p.brand}</div>
                                </th>
                            </c:forEach>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td class="fw-bold text-uppercase small bg-light">Price</td>
                            <c:forEach items="${compareList}" var="p">
                                <td class="fs-5 fw-bold text-danger">
                                    <fmt:formatNumber type="number" pattern="###,###" value="${p.price}" /> VND
                                </td>
                            </c:forEach>
                        </tr>
                        <tr>
                            <td class="fw-bold text-uppercase small bg-light">Machine Type</td>
                            <c:forEach items="${compareList}" var="p">
                                <td><span class="badge bg-light text-dark border rounded-0 px-3 py-2">${p.machineType}</span></td>
                            </c:forEach>
                        </tr>
                        <tr>
                            <td class="fw-bold text-uppercase small bg-light">Material</td>
                            <c:forEach items="${compareList}" var="p">
                                <td>${p.material}</td>
                            </c:forEach>
                        </tr>
                        <tr>
                            <td class="fw-bold text-uppercase small bg-light">Brand</td>
                            <c:forEach items="${compareList}" var="p">
                                <td>${p.brand}</td>
                            </c:forEach>
                        </tr>
                        <tr>
                            <td class="fw-bold text-uppercase small bg-light">Description</td>
                            <c:forEach items="${compareList}" var="p">
                                <td class="small text-muted text-start p-4" style="max-width: 250px;">
                                    ${p.description}
                                </td>
                            </c:forEach>
                        </tr>
                        <tr>
                            <td class="fw-bold text-uppercase small bg-light">Action</td>
                            <c:forEach items="${compareList}" var="p">
                                <td class="p-3">
                                    <div class="d-grid gap-2">
                                        <a href="detail?pid=${p.id}" class="btn btn-light rounded-0 fw-bold border">DETAIL</a>
                                        <a href="cart?action=add&pid=${p.id}" class="btn btn-dark rounded-0 fw-bold">BUY NOW</a>
                                    </div>
                                </td>
                            </c:forEach>
                        </tr>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<style>
    .comparison-table th, .comparison-table td {
        border: 1px solid #dee2e6 !important;
        vertical-align: middle;
    }
    .comparison-table .bg-light {
        background-color: #f8f9fa !important;
    }
</style>

<script>
    function removeFromCompare(pid) {
        if(confirm('Remove this product from comparison?')) {
            fetch('compare?action=remove&pid=' + pid)
            .then(response => response.json())
            .then(data => {
                if (data.status === 'removed') {
                    location.reload();
                }
            });
        }
    }

    function clearCompare() {
        if(confirm('Clear all products from comparison?')) {
            fetch('compare?action=clear')
            .then(response => response.json())
            .then(data => {
                if (data.status === 'cleared') {
                    location.reload();
                }
            });
        }
    }
</script>

<jsp:include page="includes/footer.jsp"></jsp:include>
