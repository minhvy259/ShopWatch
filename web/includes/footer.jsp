<%@page contentType="text/html" pageEncoding="UTF-8"%>
        <!-- Footer -->
        <footer class="mt-5 border-top pt-5 pb-4">
            <div class="container">
                <div class="row">
                    <div class="col-lg-4 mb-4 mb-lg-0">
                        <h6 class="footer-title">ShopWatch</h6>
                        <p class="text-muted small pe-lg-5">
                            Defining luxury through time. Our collection represents the finest in horological craftsmanship and timeless design.
                        </p>
                    </div>
                    <div class="col-6 col-lg-2">
                        <h6 class="footer-title">Collection</h6>
                        <ul class="list-unstyled small">
                            <li class="mb-2"><a href="search?txt=new" class="text-muted text-decoration-none">New Arrivals</a></li>
                            <li class="mb-2"><a href="search?txt=best" class="text-muted text-decoration-none">Best Sellers</a></li>
                            <li class="mb-2"><a href="search?txt=mechanical" class="text-muted text-decoration-none">Mechanical</a></li>
                        </ul>
                    </div>
                    <div class="col-6 col-lg-2">
                        <h6 class="footer-title">Service</h6>
                        <ul class="list-unstyled small">
                            <li class="mb-2"><a href="#" class="text-muted text-decoration-none">Warranty Policy</a></li>
                            <li class="mb-2"><a href="#" class="text-muted text-decoration-none">Shipping Info</a></li>
                            <li class="mb-2"><a href="#" class="text-muted text-decoration-none">Store Locator</a></li>
                        </ul>
                    </div>
                    <div class="col-lg-4">
                        <h6 class="footer-title">Newsletter</h6>
                        <p class="text-muted small">Stay updated with our latest releases.</p>
                        <form action="subscribe" method="post">
                            <div class="input-group mb-3">
                                <input type="email" name="email" class="form-control border-dark rounded-0 shadow-none" placeholder="Your Email" required>
                                <button class="btn btn-dark rounded-0 px-4" type="submit">Join</button>
                            </div>
                        </form>
                    </div>
                </div>
                <hr class="my-5 opacity-10">
                <div class="d-flex flex-column flex-md-row justify-content-between align-items-center">
                    <p class="text-muted small mb-0">&copy; 2024 SHOPWATCH. All Rights Reserved.</p>
                    <div class="mt-3 mt-md-0">
                        <a href="#" class="text-muted me-3"><i class="fa-brands fa-instagram"></i></a>
                        <a href="#" class="text-muted me-3"><i class="fa-brands fa-facebook-f"></i></a>
                    </div>
                </div>
            </div>
        </footer>
        <!-- Toast Notification -->
        <div class="toast-container position-fixed bottom-0 end-0 p-3">
            <div id="newsletterToast" class="toast" role="alert" aria-live="assertive" aria-atomic="true">
                <div class="toast-header bg-dark text-white">
                    <strong class="me-auto">ShopWatch Notification</strong>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="toast" aria-label="Close"></button>
                </div>
                <div class="toast-body">
                    ${sessionScope.newsletterMsg}${sessionScope.newsletterError}
                </div>
            </div>
        </div>

        <!-- Chatbox Widget -->
        <jsp:include page="chatbox.jsp"></jsp:include>

        <!-- Bootstrap Bundle with Popper -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
        
        <script>
            // Show toast if message exists
            window.addEventListener('load', function() {
                <c:if test="${not empty sessionScope.newsletterMsg or not empty sessionScope.newsletterError}">
                    const toastEl = document.getElementById('newsletterToast');
                    const toast = new bootstrap.Toast(toastEl);
                    toast.show();
                    // Clear session attributes
                    <% 
                        session.removeAttribute("newsletterMsg");
                        session.removeAttribute("newsletterError");
                    %>
                </c:if>
            });
        </script>
    </body>
</html>
