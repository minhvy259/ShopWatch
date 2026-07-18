<jsp:include page="includes/header.jsp"></jsp:include>
<%@taglib prefix="c" uri="jakarta.tags.core" %>

<div class="container my-5 pt-5 text-dark" style="min-height: 50vh;">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-5">
            <h1 class="display-6 fw-bold mb-5 text-center text-uppercase letter-spacing-2">Update Profile</h1>
            
            <c:if test="${not empty mess}">
                <div class="alert alert-danger rounded-0 border-0 mb-4" role="alert">
                    ${mess}
                </div>
            </c:if>
            
            <c:if test="${not empty success}">
                <div class="alert alert-success rounded-0 border-0 mb-4" role="alert">
                    ${success}
                </div>
            </c:if>
            
            <form action="updateProfile" method="post" class="mt-4">
                <div class="mb-4">
                    <label for="username" class="small fw-bold text-uppercase text-muted mb-2">New Username</label>
                    <input type="text" class="form-control rounded-0 border-dark bg-light py-3" id="username" name="user" value="${sessionScope.acc.username}" required>
                </div>
                <div class="mb-4">
                    <label for="password" class="small fw-bold text-uppercase text-muted mb-2">New Password</label>
                    <input type="password" class="form-control rounded-0 border-dark bg-light py-3" id="password" name="pass" required>
                </div>
                <div class="mb-5">
                    <label for="repass" class="small fw-bold text-uppercase text-muted mb-2">Confirm New Password</label>
                    <input type="password" class="form-control rounded-0 border-dark bg-light py-3" id="repass" name="repass" required>
                </div>
                <div class="d-grid mb-4">
                    <button type="submit" class="btn btn-dark rounded-0 py-3 fw-bold letter-spacing-1">SAVE CHANGES</button>
                </div>
            </form>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp"></jsp:include>
