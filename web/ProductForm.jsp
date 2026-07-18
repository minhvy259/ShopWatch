<jsp:include page="includes/header.jsp"></jsp:include>
<%@taglib prefix="c" uri="jakarta.tags.core" %>

<div class="container my-5 pt-3">
    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="d-flex align-items-center mb-4 pb-3 border-bottom">
                <a href="adminDashboard" class="btn btn-outline-dark rounded-0 px-3 me-4"><i class="fa-solid fa-arrow-left"></i> BACK</a>
                <h1 class="display-6 fw-bold text-uppercase letter-spacing-1 mb-0">${product == null ? 'Add New Product' : 'Edit Product'}</h1>
            </div>

            <div class="bg-white p-4 p-md-5 shadow-sm border">
                <form action="${product == null ? 'addProduct' : 'editProduct'}" method="post">
                    <c:if test="${product != null}">
                        <input type="hidden" name="id" value="${product.id}">
                    </c:if>

                    <div class="row g-4 mb-4">
                        <div class="col-md-6">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Product Name</label>
                            <input type="text" class="form-control rounded-0 border-dark py-2" name="name" value="${product.name}" required>
                        </div>
                        <div class="col-md-6">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Brand</label>
                            <input type="text" class="form-control rounded-0 border-dark py-2" name="brand" value="${product.brand}" required>
                        </div>
                    </div>

                    <div class="row g-4 mb-4">
                        <div class="col-md-4">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Original Price (VND)</label>
                            <input type="number" step="0.01" class="form-control rounded-0 border-dark py-2" id="originalPrice" name="originalPrice" value="${product.originalPrice == null ? '0' : product.originalPrice}" oninput="calculateDiscount()">
                            <div class="form-text small">RRP / Before Sale Price</div>
                        </div>
                        <div class="col-md-4">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Sale Price (VND)</label>
                            <input type="number" step="0.01" class="form-control rounded-0 border-dark py-2" id="price" name="price" value="${product.price}" required oninput="calculateDiscount()">
                            <div class="form-text small">Final Selling Price</div>
                        </div>
                        <div class="col-md-4">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Discount (%)</label>
                            <div class="input-group">
                                <input type="number" class="form-control rounded-0 border-dark py-2" id="discountPercent" placeholder="0" oninput="calculatePriceFromDiscount()">
                                <span class="input-group-text rounded-0 border-dark bg-dark text-white fw-bold">% OFF</span>
                            </div>
                            <div id="discountStatus" class="form-text small text-danger fw-bold mt-1"></div>
                        </div>
                    </div>

                    <script>
                        function calculateDiscount() {
                            const original = parseFloat(document.getElementById('originalPrice').value) || 0;
                            const current = parseFloat(document.getElementById('price').value) || 0;
                            const display = document.getElementById('discountPercent');
                            const status = document.getElementById('discountStatus');
                            
                            if (original > current && original > 0) {
                                const percent = Math.round(((original - current) / original) * 100);
                                display.value = percent;
                                status.innerText = `READY: Product will show as ${percent}% OFF`;
                                status.className = "form-text small text-success fw-bold mt-1";
                            } else {
                                display.value = 0;
                                status.innerText = original > 0 && current >= original ? "NOTE: Price is not discounted." : "";
                                status.className = "form-text small text-muted mt-1";
                            }
                        }

                        function calculatePriceFromDiscount() {
                            const original = parseFloat(document.getElementById('originalPrice').value) || 0;
                            const percent = parseFloat(document.getElementById('discountPercent').value) || 0;
                            const priceInput = document.getElementById('price');
                            
                            if (original > 0 && percent > 0) {
                                const newPrice = original - (original * (percent / 100));
                                priceInput.value = newPrice.toFixed(2);
                                document.getElementById('discountStatus').innerText = `CALCULATED: Price set based on ${percent}% OFF`;
                                document.getElementById('discountStatus').className = "form-text small text-success fw-bold mt-1";
                            }
                        }
                        
                        // Initial calculation of discount % on load
                        window.addEventListener('load', calculateDiscount);
                    </script>

                    <div class="row g-4 mb-4">
                        <div class="col-md-4">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Category</label>
                            <select class="form-select rounded-0 border-dark py-2" name="categoryId" required>
                                <option value="1" ${product.categoryId == 1 ? 'selected' : ''}>Men's Watches</option>
                                <option value="2" ${product.categoryId == 2 ? 'selected' : ''}>Women's Watches</option>
                                <option value="3" ${product.categoryId == 3 ? 'selected' : ''}>Couple Watches</option>
                                <option value="4" ${product.categoryId == 4 ? 'selected' : ''}>Accessories</option>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Movement Type</label>
                            <select class="form-select rounded-0 border-dark py-2" name="machineType" required>
                                <option value="Automatic" ${product.machineType == 'Automatic' ? 'selected' : ''}>Automatic</option>
                                <option value="Mechanical" ${product.machineType == 'Mechanical' ? 'selected' : ''}>Mechanical</option>
                                <option value="Quartz" ${product.machineType == 'Quartz' ? 'selected' : ''}>Quartz</option>
                                <option value="Smartwatch" ${product.machineType == 'Smartwatch' ? 'selected' : ''}>Smartwatch</option>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="small fw-bold text-uppercase text-muted mb-2">Material</label>
                            <input type="text" class="form-control rounded-0 border-dark py-2" name="material" value="${product.material}" placeholder="e.g., Stainless Steel, Leather" required>
                        </div>
                    </div>

                    <div class="mb-4">
                        <label class="small fw-bold text-uppercase text-muted mb-2">Image URL</label>
                        <input type="text" class="form-control rounded-0 border-dark py-2" name="imageUrl" value="${product.imageUrl}" placeholder="images/your-watch.png or https://..." required>
                        <div class="form-text mt-2 small text-muted">Please provide a valid direct image link. (A transparent background 1:1 ratio image works best).</div>
                    </div>

                    <div class="mb-5">
                        <label class="small fw-bold text-uppercase text-muted mb-2">Description</label>
                        <textarea class="form-control rounded-0 border-dark py-2" name="description" rows="5" required>${product.description}</textarea>
                    </div>

                    <div class="d-grid">
                        <button type="submit" class="btn btn-dark rounded-0 py-3 fw-bold letter-spacing-1 fs-5">
                            ${product == null ? 'SAVE NEW PRODUCT' : 'UPDATE PRODUCT'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp"></jsp:include>
