<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>ShopWatch | Luxury Timepieces</title>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <!-- Bootstrap 5 -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
        <!-- Font Awesome -->
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
        <!-- Custom CSS -->
        <link rel="stylesheet" href="css/style.css?v=2">
        <style>
            #searchHistoryDropdown {
                display: none;
                position: absolute;
                top: 100%;
                left: 0;
                width: 280px;
                background: white;
                box-shadow: 0 10px 30px rgba(0,0,0,0.1);
                border-radius: 8px;
                z-index: 1050;
                margin-top: 10px;
                padding: 15px;
            }
            .history-item:hover {
                background-color: #f8f9fa;
                border-radius: 4px;
            }
            .delete-history {
                color: #dc3545;
                cursor: pointer;
                opacity: 0.3;
                transition: opacity 0.2s;
            }
            .history-item:hover .delete-history {
                opacity: 1;
            }
        </style>
    </head>
    <body>
        <!-- Top Bar -->
        <div class="top-bar d-none d-lg-block">
            <div class="container d-flex justify-content-between">
                <div>
                    <i class="fa-solid fa-phone me-2"></i> Hotline: 1900 6789
                    <span class="mx-3">|</span>
                    <i class="fa-solid fa-location-dot me-2"></i> Showroom System
                </div>
                <div>
                    Free shipping on orders over 5.000.000 VND
                </div>
            </div>
        </div>

        <!-- Navigation -->
        <nav class="navbar navbar-expand-lg navbar-light bg-white border-bottom sticky-top py-3">
            <div class="container">
                <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarContent">
                    <span class="navbar-toggler-icon"></span>
                </button>
                
                <div class="collapse navbar-collapse" id="navbarContent">
                    <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                        <li class="nav-item"><a class="nav-link" href="home">Home</a></li>
                        <li class="nav-item"><a class="nav-link" href="category?cid=1">Men</a></li>
                        <li class="nav-item"><a class="nav-link" href="category?cid=2">Women</a></li>
                        <li class="nav-item"><a class="nav-link" href="category?cid=3">Couple</a></li>
                        <li class="nav-item"><a class="nav-link" href="category?cid=4">Accessories</a></li>
                    </ul>
                    
                    <a class="navbar-brand mx-auto d-none d-lg-block" href="home">
                        <span class="text-danger">SHOP</span>WATCH
                    </a>

                    <div class="d-flex align-items-center ms-auto">
                        <!-- Dark Mode Toggle -->
                        <button id="darkModeToggle" class="btn btn-sm btn-link text-dark mx-2 p-0 border-0 shadow-none" title="Toggle Dark Mode">
                            <i id="darkModeIcon" class="fa-solid fa-moon fs-5"></i>
                        </button>

                        <div class="position-relative me-3">
                            <div class="d-flex align-items-center border-bottom pb-1">
                                <form id="searchForm" action="search" method="get" class="d-flex align-items-center">
                                    <input type="text" id="searchInput" name="txt" value="${txtS}" 
                                           class="form-control form-control-sm border-0 bg-transparent shadow-none pe-4" 
                                           placeholder="Search watches..." 
                                           style="width: 160px; outline: none;" 
                                           autocomplete="off">
                                    <button type="submit" class="btn btn-sm btn-link text-dark p-0"><i class="fa-solid fa-magnifying-glass fs-5"></i></button>
                                </form>
                                <c:if test="${not empty txtS}">
                                    <a href="home" class="text-danger position-absolute end-0 me-4 pe-2 text-decoration-none" style="top: 50%; transform: translateY(-50%);" title="Clear Search Filter"><i class="fa-solid fa-xmark"></i></a>
                                </c:if>
                            </div>
                            
                            <!-- Custom History Dropdown -->
                            <div id="searchHistoryDropdown">
                                <div class="d-flex justify-content-between align-items-center mb-2 px-1">
                                    <span class="small fw-bold text-muted text-uppercase">Recent Searches</span>
                                    <a href="javascript:void(0)" onclick="clearAllHistory()" class="small text-danger text-decoration-none">Clear All</a>
                                </div>
                                <div id="historyItems">
                                    <!-- Dynamic items will be injected here -->
                                </div>
                            </div>
                        </div>

                        <a href="wishlist" class="text-dark mx-3 position-relative" title="My Wishlist">
                            <i class="fa-solid fa-heart fs-5"></i>
                        </a>

                        <a href="compare" class="text-dark mx-3 position-relative" title="Compare Watches">
                            <i class="fa-solid fa-arrows-left-right fs-5"></i>
                            <span id="compare-counter" class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-dark ${empty compareList ? 'd-none' : ''}" style="font-size: 0.6rem;">
                                ${compareList.size()}
                            </span>
                        </a>

                        <a href="cart" class="text-dark mx-3 position-relative">
                            <i class="fa-solid fa-bag-shopping fs-5"></i>
                            <c:if test="${not empty cart.items}">
                                <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger" style="font-size: 0.6rem;">
                                    ${cart.items.size()}
                                </span>
                            </c:if>
                        </a>
                        
                        <c:choose>
                            <c:when test="${not empty sessionScope.acc}">
                                <div class="dropdown">
                                    <a class="text-dark mx-3 dropdown-toggle text-decoration-none fw-bold" href="#" data-bs-toggle="dropdown">
                                        <i class="fa-solid fa-user-circle me-1"></i> ${sessionScope.acc.username}
                                    </a>
                                    <ul class="dropdown-menu dropdown-menu-end border-0 shadow">
                                        <c:if test="${sessionScope.acc.admin}">
                                            <li><a class="dropdown-item fw-bold text-danger" href="adminDashboard"><i class="fa-solid fa-screwdriver-wrench me-2"></i>Admin Dashboard</a></li>
                                            <li><hr class="dropdown-divider"></li>
                                        </c:if>
                                        <li><a class="dropdown-item" href="updateProfile">Update Profile</a></li>
                                        <li><hr class="dropdown-divider"></li>
                                        <li><a class="dropdown-item" href="logout">Logout</a></li>
                                    </ul>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <a href="login" class="text-dark mx-3"><i class="fa-solid fa-user fs-5"></i></a>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </nav>

        <script>
            const searchInput = document.getElementById('searchInput');
            const historyDropdown = document.getElementById('searchHistoryDropdown');
            const historyItemsContainer = document.getElementById('historyItems');
            const searchForm = document.getElementById('searchForm');

            // Load and Render History
            function renderHistory() {
                const history = JSON.parse(localStorage.getItem('searchHistory') || '[]');
                if (history.length === 0) {
                    historyDropdown.style.display = 'none';
                    return;
                }

                historyItemsContainer.innerHTML = history.map((term, index) => `
                    <div class="history-item d-flex justify-content-between align-items-center py-2 px-2">
                        <a href="search?txt=\${encodeURIComponent(term)}" class="text-decoration-none text-dark flex-grow-1 small">
                            <i class="fa-solid fa-clock-rotate-left text-muted me-2" style="font-size: 0.8rem;"></i> \${term}
                        </a>
                        <i class="fa-solid fa-times delete-history ms-2" onclick="removeFromHistory(\${index})"></i>
                    </div>
                `).join('');
            }

            // Show dropdown on focus
            searchInput.addEventListener('focus', () => {
                renderHistory();
                const history = JSON.parse(localStorage.getItem('searchHistory') || '[]');
                if (history.length > 0) historyDropdown.style.display = 'block';
            });

            // Hide dropdown when clicking outside
            document.addEventListener('click', (e) => {
                if (!historyDropdown.contains(e.target) && e.target !== searchInput) {
                    historyDropdown.style.display = 'none';
                }
            });

            // Save history on form submit
            searchForm.addEventListener('submit', () => {
                const term = searchInput.value.trim();
                if (term) {
                    let history = JSON.parse(localStorage.getItem('searchHistory') || '[]');
                    // Remove if exists and add to front
                    history = history.filter(item => item !== term);
                    history.unshift(term);
                    // Keep max 8
                    if (history.length > 8) history.pop();
                    localStorage.setItem('searchHistory', JSON.stringify(history));
                }
            });

            function removeFromHistory(index) {
                let history = JSON.parse(localStorage.getItem('searchHistory') || '[]');
                history.splice(index, 1);
                localStorage.setItem('searchHistory', JSON.stringify(history));
                renderHistory();
            }

            function clearAllHistory() {
                localStorage.removeItem('searchHistory');
                historyDropdown.style.display = 'none';
            }

            // --- DARK MODE LOGIC ---
            const body = document.body;
            const darkModeToggle = document.getElementById('darkModeToggle');
            const darkModeIcon = document.getElementById('darkModeIcon');

            // Function to set theme
            function setTheme(isDark) {
                if (isDark) {
                    body.classList.add('dark-mode');
                    darkModeIcon.classList.replace('fa-moon', 'fa-sun');
                    darkModeToggle.classList.replace('text-dark', 'text-light');
                    localStorage.setItem('theme', 'dark');
                } else {
                    body.classList.remove('dark-mode');
                    darkModeIcon.classList.replace('fa-sun', 'fa-moon');
                    darkModeToggle.classList.replace('text-light', 'text-dark');
                    localStorage.setItem('theme', 'light');
                }
            }

            // Load saved theme
            const savedTheme = localStorage.getItem('theme');
            if (savedTheme === 'dark') {
                setTheme(true);
            }

            // Toggle listener
            darkModeToggle.addEventListener('click', (e) => {
                e.preventDefault();
                const isDark = body.classList.contains('dark-mode');
                setTheme(!isDark);
            });

            // --- WISHLIST AJAX ---
            function toggleWishlist(btn, productId) {
                fetch('toggleWishlist?productId=' + productId)
                .then(response => response.json())
                .then(data => {
                    if (data.status === 'added') {
                        const icon = btn.querySelector('i');
                        icon.classList.replace('fa-regular', 'fa-solid');
                        icon.classList.replace('text-muted', 'text-danger');
                        alert(data.message);
                    } else if (data.status === 'removed') {
                        const icon = btn.querySelector('i');
                        icon.classList.replace('fa-solid', 'fa-regular');
                        icon.classList.replace('text-danger', 'text-muted');
                        alert(data.message);
                    } else if (data.status === 'error') {
                        alert(data.message);
                        if (data.message.includes("login")) {
                            window.location.href = 'login';
                        }
                    }
                })
                .catch(error => {
                    console.error('Error:', error);
                    alert('An error occurred. Please try again.');
                });
            }

            // --- COMPARISON AJAX ---
            function toggleCompare(btn, productId) {
                fetch('compare?action=add&pid=' + productId)
                .then(response => response.json())
                .then(data => {
                    if (data.status === 'added' || data.status === 'info') {
                        // Refresh the sticky bar
                        location.reload(); // Simple approach for now to reflect JSP changes
                    } else if (data.status === 'error') {
                        alert(data.message);
                    }
                })
                .catch(error => {
                    console.error('Error:', error);
                    alert('An error occurred. Please try again.');
                });
            }

            function removeFromCompareBar(pid) {
                fetch('compare?action=remove&pid=' + pid)
                .then(response => response.json())
                .then(data => {
                    if (data.status === 'removed') {
                        location.reload();
                    }
                });
            }

            function clearCompareBar() {
                fetch('compare?action=clear')
                .then(response => response.json())
                .then(data => {
                    if (data.status === 'cleared') {
                        location.reload();
                    }
                });
            }
        </script>

        <!-- Comparison Sticky Bar -->
        <div id="compare-sticky-container" class="${empty compareList ? 'd-none' : ''}">
            <div class="compare-sticky-bar">
                <div class="container d-flex align-items-center justify-content-between h-100 position-relative">
                    <div class="compare-items-wrapper d-flex align-items-center gap-4 py-2">
                        <c:forEach items="${compareList}" var="p">
                            <div class="compare-slot bg-white border position-relative">
                                <button class="btn-remove-mini" onclick="removeFromCompareBar(${p.id})">×</button>
                                <img src="${p.imageUrl}" alt="${p.name}">
                                <div class="item-name-mini text-truncate px-1">${p.name}</div>
                            </div>
                        </c:forEach>
                        <c:forEach begin="${compareList.size()}" end="3">
                            <div class="compare-slot-empty border-dashed d-flex flex-column align-items-center justify-content-center text-muted">
                                <i class="fa-solid fa-plus fs-4 opacity-25"></i>
                                <span class="small mt-1 opacity-50">Thêm sản phẩm</span>
                            </div>
                        </c:forEach>
                    </div>
                    
                    <div class="compare-actions d-flex flex-column align-items-center gap-2">
                        <a href="compare" class="btn btn-dark-luxury px-5 py-2 fw-bold text-uppercase">So sánh ngay</a>
                        <a href="javascript:void(0)" onclick="clearCompareBar()" class="text-primary small text-decoration-none">Xóa tất cả sản phẩm</a>
                    </div>
                    
                    <button class="btn-collapse" onclick="toggleCompareBar()">
                        Thu gọn <i class="fa-solid fa-chevron-down ms-2"></i>
                    </button>
                </div>
            </div>
        </div>

        <style>
            .compare-sticky-bar {
                position: fixed;
                bottom: 0;
                left: 0;
                width: 100%;
                height: 140px;
                background: #fff;
                box-shadow: 0 -10px 30px rgba(0,0,0,0.1);
                z-index: 9999;
                border-top: 2px solid #eee;
                transition: transform 0.4s cubic-bezier(0.4, 0, 0.2, 1);
            }
            .compare-sticky-bar.collapsed {
                transform: translateY(calc(100% - 40px));
            }
            .compare-slot, .compare-slot-empty {
                width: 100px;
                height: 100px;
                border-radius: 4px;
                flex-shrink: 0;
            }
            .compare-slot img {
                width: 100%;
                height: 75px;
                object-fit: contain;
                padding: 5px;
            }
            .item-name-mini {
                font-size: 10px;
                font-weight: 500;
                background: #f8f9fa;
                text-align: center;
                border-top: 1px solid #eee;
                padding: 2px 0;
            }
            .btn-remove-mini {
                position: absolute;
                top: -8px;
                right: -8px;
                width: 20px;
                height: 20px;
                background: #000;
                color: #fff;
                border: none;
                border-radius: 50%;
                font-size: 14px;
                line-height: 1;
                display: flex;
                align-items: center;
                justify-content: center;
                z-index: 2;
                box-shadow: 0 2px 5px rgba(0,0,0,0.2);
            }
            .compare-slot-empty {
                border: 2px dashed #ddd;
                background: #fcfcfc;
            }
            .btn-dark-luxury {
                background: #b5b5b5;
                color: white;
                border: none;
                border-radius: 4px;
                font-size: 12px;
                letter-spacing: 0.5px;
                transition: 0.3s;
            }
            .btn-dark-luxury:hover {
                background: #000;
                color: white;
            }
            .btn-collapse {
                position: absolute;
                top: -30px;
                right: 30px;
                background: #fff;
                border: 1px solid #eee;
                border-bottom: none;
                padding: 5px 15px;
                border-radius: 8px 8px 0 0;
                font-size: 12px;
                color: #666;
                box-shadow: 0 -5px 15px rgba(0,0,0,0.05);
            }
            .border-dashed {
                border-style: dashed !important;
            }
        </style>
        
        <script>
            function toggleCompareBar() {
                const bar = document.querySelector('.compare-sticky-bar');
                const btn = document.querySelector('.btn-collapse');
                bar.classList.toggle('collapsed');
                if(bar.classList.contains('collapsed')) {
                    btn.innerHTML = 'Mở rộng <i class="fa-solid fa-chevron-up ms-2"></i>';
                } else {
                    btn.innerHTML = 'Thu gọn <i class="fa-solid fa-chevron-down ms-2"></i>';
                }
            }
        </script>
