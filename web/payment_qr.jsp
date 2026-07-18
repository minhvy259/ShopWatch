<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="includes/header.jsp"></jsp:include>

<div class="container my-5 pt-5 text-dark" style="min-height: 70vh;">
    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="text-center mb-5">
                <i class="fa-solid fa-circle-check text-success display-1 mb-3"></i>
                <h2 class="fw-bold text-uppercase letter-spacing-2">Order Placed Successfully!</h2>
                <p class="text-muted fs-5">Please complete your payment via Bank Transfer to finish your order.</p>
            </div>

            <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
                <div class="row g-0">
                    <!-- QR Code Section -->
                    <div class="col-md-6 bg-light p-4 p-md-5 d-flex flex-column align-items-center justify-content-center border-end">
                        <h4 class="fw-bold mb-4 text-center">Scan to Pay</h4>
                        
                        <!-- VietQR API Image -->
                        <!-- Bank ID for MB Bank is 'mb' or '970422'. We'll use mb. Account: 6868686868 -->
                        <div class="bg-white p-3 rounded-4 shadow-sm mb-4" style="max-width: 250px;">
                            <img src="https://img.vietqr.io/image/mb-6868686868-compact2.png?amount=${totalAmount}&addInfo=${orderCode}&accountName=ShopWatch" 
                                 alt="VietQR Code" class="img-fluid rounded-3">
                        </div>
                        
                        <div class="text-center">
                            <p class="mb-1 text-muted small">Open your banking app and scan the QR code above.</p>
                            <span class="badge bg-primary rounded-pill px-3 py-2 fw-medium">
                                <i class="fa-solid fa-bolt text-warning me-1"></i> Fast & Secure Payment
                            </span>
                        </div>
                    </div>

                    <!-- Manual Transfer Details Section -->
                    <div class="col-md-6 p-4 p-md-5 bg-white">
                        <h4 class="fw-bold mb-4">Transfer Details</h4>
                        
                        <div class="d-flex flex-column gap-3">
                            <div class="p-3 bg-light rounded-3">
                                <span class="d-block small text-muted text-uppercase fw-bold mb-1">Bank Name</span>
                                <div class="fs-5 fw-bold text-dark">MB Bank</div>
                            </div>

                            <div class="p-3 bg-light rounded-3 position-relative">
                                <span class="d-block small text-muted text-uppercase fw-bold mb-1">Account Name</span>
                                <div class="fs-5 fw-bold text-dark">SHOPWATCH</div>
                            </div>
                            
                            <div class="p-3 bg-light rounded-3 position-relative">
                                <span class="d-block small text-muted text-uppercase fw-bold mb-1">Account Number</span>
                                <div class="d-flex justify-content-between align-items-center">
                                    <div class="fs-4 fw-bold text-primary font-monospace" id="accNumber">6868686868</div>
                                    <button class="btn btn-sm btn-outline-secondary rounded-circle" onclick="copyToClipboard('accNumber')" title="Copy Account Number">
                                        <i class="fa-regular fa-copy"></i>
                                    </button>
                                </div>
                            </div>
                            
                            <div class="p-3 bg-light rounded-3 position-relative">
                                <span class="d-block small text-muted text-uppercase fw-bold mb-1">Total Amount</span>
                                <div class="fs-4 fw-bold text-danger font-monospace">
                                    <fmt:formatNumber type="number" pattern="###,###" value="${totalAmount}" /> VND
                                </div>
                            </div>

                            <div class="p-3 bg-light rounded-3 position-relative border border-primary border-2 border-opacity-25">
                                <span class="d-block small text-primary text-uppercase fw-bold mb-1">Transfer Memo (Important)</span>
                                <div class="d-flex justify-content-between align-items-center">
                                    <div class="fs-4 fw-bold text-dark font-monospace" id="orderMemo">${orderCode}</div>
                                    <button class="btn btn-sm btn-outline-primary rounded-circle" onclick="copyToClipboard('orderMemo')" title="Copy Transfer Memo">
                                        <i class="fa-regular fa-copy"></i>
                                    </button>
                                </div>
                            </div>
                        </div>

                        <div class="mt-5 text-center">
                            <a href="home" class="btn btn-dark btn-lg w-100 rounded-0 fw-bold letter-spacing-1 py-3">
                                I HAVE COMPLETED PAYMENT
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Toast for Copy Notification -->
<div class="position-fixed bottom-0 end-0 p-3" style="z-index: 11">
  <div id="copyToast" class="toast align-items-center text-white bg-success border-0" role="alert" aria-live="assertive" aria-atomic="true">
    <div class="d-flex">
      <div class="toast-body">
        <i class="fa-solid fa-circle-check me-2"></i> Copied to clipboard!
      </div>
      <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
    </div>
  </div>
</div>

<script>
    function copyToClipboard(elementId) {
        var copyText = document.getElementById(elementId).innerText;
        navigator.clipboard.writeText(copyText).then(function() {
            var toastEl = document.getElementById('copyToast');
            var toast = new bootstrap.Toast(toastEl, {delay: 2000});
            toast.show();
        }, function(err) {
            console.error('Could not copy text: ', err);
        });
    }
</script>

<style>
    .font-monospace {
        font-family: 'Courier New', Courier, monospace;
        letter-spacing: 1px;
    }
</style>

<jsp:include page="includes/footer.jsp"></jsp:include>
