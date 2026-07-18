<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!-- Chatbox Widget -->
<div id="chatbox-widget">
    <!-- Toggle Button -->
    <button id="chatbox-toggle" onclick="toggleChatbox()" title="Chat với ShopWatch">
        <i class="fa-solid fa-comments" id="chatbox-toggle-icon"></i>
        <span class="chatbox-pulse"></span>
    </button>

    <!-- Chat Window -->
    <div id="chatbox-window">
        <!-- Header -->
        <div class="chatbox-header">
            <div class="chatbox-header-info">
                <div class="chatbox-avatar">
                    <i class="fa-solid fa-robot"></i>
                </div>
                <div>
                    <div class="chatbox-title">ShopWatch Assistant</div>
                    <div class="chatbox-status">
                        <span class="status-dot"></span> Online
                    </div>
                </div>
            </div>
            <div style="display:flex;gap:6px;">
                <button class="chatbox-close" onclick="clearChatHistory()" title="Xóa lịch sử chat">
                    <i class="fa-solid fa-trash-can" style="font-size:13px;"></i>
                </button>
                <button class="chatbox-close" onclick="toggleChatbox()">
                    <i class="fa-solid fa-xmark"></i>
                </button>
            </div>
        </div>

        <!-- Messages -->
        <div class="chatbox-messages" id="chatbox-messages">
            <!-- Welcome message -->
            <div class="chat-msg bot-msg">
                <div class="msg-avatar"><i class="fa-solid fa-robot"></i></div>
                <div class="msg-content">
                    <div class="msg-bubble">
                        Xin chào! 👋 Mình là trợ lý ảo của <strong>ShopWatch</strong>. Mình có thể giúp bạn tìm đồng hồ, xem giá, hoặc giải đáp thắc mắc. Hãy hỏi mình nhé! 😊
                    </div>
                    <div class="msg-time">Trợ lý ảo</div>
                </div>
            </div>
        </div>

        <!-- Quick Suggestions -->
        <div class="chatbox-suggestions" id="chatbox-suggestions">
            <button class="suggestion-chip" onclick="sendSuggestion('Đồng hồ nam')">⌚ Đồng hồ nam</button>
            <button class="suggestion-chip" onclick="sendSuggestion('Sản phẩm đang sale')">🔥 Đang sale</button>
            <button class="suggestion-chip" onclick="sendSuggestion('Đồng hồ rẻ nhất')">💰 Giá tốt</button>
            <button class="suggestion-chip" onclick="sendSuggestion('Chính sách bảo hành')">🛡️ Bảo hành</button>
            <button class="suggestion-chip" onclick="sendSuggestion('Phí ship')">🚚 Giao hàng</button>
        </div>

        <!-- Input -->
        <div class="chatbox-input-area">
            <input type="text" id="chatbox-input" placeholder="Nhập tin nhắn..." 
                   onkeydown="if(event.key==='Enter')sendChatMessage()" autocomplete="off">
            <button class="chatbox-send" onclick="sendChatMessage()">
                <i class="fa-solid fa-paper-plane"></i>
            </button>
        </div>
    </div>
</div>

<style>
    /* ========== CHATBOX TOGGLE BUTTON ========== */
    #chatbox-toggle {
        position: fixed;
        bottom: 30px;
        right: 30px;
        width: 60px;
        height: 60px;
        border-radius: 50%;
        border: none;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        font-size: 24px;
        cursor: pointer;
        box-shadow: 0 8px 32px rgba(102, 126, 234, 0.4);
        z-index: 10000;
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        display: flex;
        align-items: center;
        justify-content: center;
    }
    #chatbox-toggle:hover {
        transform: scale(1.1);
        box-shadow: 0 12px 40px rgba(102, 126, 234, 0.6);
    }
    .chatbox-pulse {
        position: absolute;
        width: 100%;
        height: 100%;
        border-radius: 50%;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        animation: chatPulse 2s ease-out infinite;
        z-index: -1;
    }
    @keyframes chatPulse {
        0% { transform: scale(1); opacity: 0.5; }
        100% { transform: scale(1.8); opacity: 0; }
    }

    /* ========== CHAT WINDOW ========== */
    #chatbox-window {
        position: fixed;
        bottom: 100px;
        right: 30px;
        width: 400px;
        height: 560px;
        background: #ffffff;
        border-radius: 20px;
        box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15), 0 0 0 1px rgba(0, 0, 0, 0.05);
        z-index: 10001;
        display: none;
        flex-direction: column;
        overflow: hidden;
        opacity: 0;
        transform: translateY(20px) scale(0.95);
        transition: opacity 0.3s ease, transform 0.3s ease;
    }
    #chatbox-window.open {
        display: flex;
        opacity: 1;
        transform: translateY(0) scale(1);
    }

    /* ========== HEADER ========== */
    .chatbox-header {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        padding: 16px 20px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        flex-shrink: 0;
    }
    .chatbox-header-info {
        display: flex;
        align-items: center;
        gap: 12px;
    }
    .chatbox-avatar {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.2);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 18px;
        color: white;
        backdrop-filter: blur(10px);
    }
    .chatbox-title {
        color: white;
        font-weight: 700;
        font-size: 15px;
    }
    .chatbox-status {
        color: rgba(255, 255, 255, 0.8);
        font-size: 12px;
        display: flex;
        align-items: center;
        gap: 5px;
    }
    .status-dot {
        width: 8px;
        height: 8px;
        background: #4ade80;
        border-radius: 50%;
        display: inline-block;
        animation: dotBlink 2s infinite;
    }
    @keyframes dotBlink { 50% { opacity: 0.5; } }
    .chatbox-close {
        background: rgba(255, 255, 255, 0.15);
        border: none;
        color: white;
        width: 32px;
        height: 32px;
        border-radius: 50%;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 16px;
        transition: background 0.2s;
    }
    .chatbox-close:hover { background: rgba(255, 255, 255, 0.3); }

    /* ========== MESSAGES ========== */
    .chatbox-messages {
        flex: 1;
        overflow-y: auto;
        padding: 16px;
        display: flex;
        flex-direction: column;
        gap: 12px;
        background: #f8f9fd;
        scroll-behavior: smooth;
    }
    .chatbox-messages::-webkit-scrollbar { width: 4px; }
    .chatbox-messages::-webkit-scrollbar-thumb { background: #ccc; border-radius: 4px; }

    .chat-msg {
        display: flex;
        gap: 8px;
        max-width: 85%;
        animation: msgSlideIn 0.3s ease-out;
    }
    @keyframes msgSlideIn {
        from { opacity: 0; transform: translateY(10px); }
        to { opacity: 1; transform: translateY(0); }
    }
    .bot-msg { align-self: flex-start; }
    .user-msg { align-self: flex-end; flex-direction: row-reverse; }
    .msg-avatar {
        width: 30px;
        height: 30px;
        border-radius: 50%;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 13px;
        color: white;
        flex-shrink: 0;
    }
    .user-msg .msg-avatar {
        background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
    }
    .msg-content { display: flex; flex-direction: column; gap: 4px; }
    .msg-bubble {
        padding: 10px 14px;
        border-radius: 16px;
        font-size: 13.5px;
        line-height: 1.5;
        word-wrap: break-word;
    }
    .bot-msg .msg-bubble {
        background: white;
        color: #333;
        border-bottom-left-radius: 4px;
        box-shadow: 0 2px 8px rgba(0,0,0,0.06);
    }
    .user-msg .msg-bubble {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        border-bottom-right-radius: 4px;
    }
    .msg-time {
        font-size: 10px;
        color: #999;
        padding: 0 4px;
    }
    .user-msg .msg-time { text-align: right; }

    /* ========== PRODUCT CARDS IN CHAT ========== */
    .chat-products {
        display: flex;
        gap: 8px;
        overflow-x: auto;
        padding: 8px 0;
        scroll-snap-type: x mandatory;
    }
    .chat-products::-webkit-scrollbar { height: 3px; }
    .chat-products::-webkit-scrollbar-thumb { background: #ccc; border-radius: 3px; }
    .chat-product-card {
        min-width: 150px;
        max-width: 150px;
        background: white;
        border-radius: 12px;
        overflow: hidden;
        box-shadow: 0 2px 12px rgba(0,0,0,0.08);
        cursor: pointer;
        transition: transform 0.2s, box-shadow 0.2s;
        text-decoration: none;
        color: inherit;
        scroll-snap-align: start;
        flex-shrink: 0;
    }
    .chat-product-card:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 20px rgba(0,0,0,0.12);
    }
    .chat-product-card img {
        width: 100%;
        height: 100px;
        object-fit: contain;
        background: #f8f9fa;
        padding: 8px;
    }
    .chat-product-info {
        padding: 8px 10px;
    }
    .chat-product-brand {
        font-size: 9px;
        text-transform: uppercase;
        letter-spacing: 1px;
        color: #888;
        font-weight: 600;
    }
    .chat-product-name {
        font-size: 12px;
        font-weight: 600;
        color: #333;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        margin: 2px 0;
    }
    .chat-product-price {
        font-size: 11px;
        font-weight: 700;
        color: #667eea;
    }
    .chat-product-old-price {
        font-size: 10px;
        text-decoration: line-through;
        color: #bbb;
        margin-left: 4px;
    }
    .chat-product-discount {
        display: inline-block;
        background: #ff4757;
        color: white;
        font-size: 9px;
        font-weight: 700;
        padding: 1px 5px;
        border-radius: 4px;
        margin-top: 2px;
    }

    /* ========== TYPING INDICATOR ========== */
    .typing-indicator {
        display: flex;
        gap: 4px;
        padding: 12px 16px;
    }
    .typing-indicator span {
        width: 8px;
        height: 8px;
        background: #ccc;
        border-radius: 50%;
        animation: typingBounce 1.4s infinite;
    }
    .typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
    .typing-indicator span:nth-child(3) { animation-delay: 0.4s; }
    @keyframes typingBounce {
        0%, 60%, 100% { transform: translateY(0); }
        30% { transform: translateY(-8px); }
    }

    /* ========== SUGGESTIONS ========== */
    .chatbox-suggestions {
        display: flex;
        gap: 6px;
        padding: 8px 16px;
        overflow-x: auto;
        background: #f8f9fd;
        border-top: 1px solid rgba(0,0,0,0.05);
        flex-shrink: 0;
    }
    .chatbox-suggestions::-webkit-scrollbar { display: none; }
    .suggestion-chip {
        background: white;
        border: 1px solid #e2e8f0;
        padding: 6px 12px;
        border-radius: 20px;
        font-size: 12px;
        cursor: pointer;
        white-space: nowrap;
        transition: all 0.2s;
        color: #555;
        flex-shrink: 0;
    }
    .suggestion-chip:hover {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        border-color: transparent;
        transform: translateY(-1px);
    }

    /* ========== INPUT ========== */
    .chatbox-input-area {
        display: flex;
        align-items: center;
        padding: 12px 16px;
        gap: 8px;
        border-top: 1px solid rgba(0,0,0,0.08);
        background: white;
        flex-shrink: 0;
    }
    #chatbox-input {
        flex: 1;
        border: 1px solid #e2e8f0;
        border-radius: 24px;
        padding: 10px 16px;
        font-size: 13px;
        outline: none;
        transition: border-color 0.2s, box-shadow 0.2s;
        background: #f8f9fd;
    }
    #chatbox-input:focus {
        border-color: #667eea;
        box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
        background: white;
    }
    .chatbox-send {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        border: none;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 15px;
        transition: transform 0.2s, box-shadow 0.2s;
        flex-shrink: 0;
    }
    .chatbox-send:hover {
        transform: scale(1.05);
        box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
    }

    /* ========== DARK MODE ========== */
    body.dark-mode #chatbox-window {
        background: #1a1a2e;
        box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4), 0 0 0 1px rgba(255, 255, 255, 0.05);
    }
    body.dark-mode .chatbox-messages { background: #16213e; }
    body.dark-mode .bot-msg .msg-bubble {
        background: #1a1a2e;
        color: #e0e0e0;
        box-shadow: 0 2px 8px rgba(0,0,0,0.2);
    }
    body.dark-mode .msg-time { color: #666; }
    body.dark-mode .chatbox-suggestions { background: #16213e; border-color: rgba(255,255,255,0.05); }
    body.dark-mode .suggestion-chip {
        background: #1a1a2e;
        border-color: rgba(255,255,255,0.1);
        color: #aaa;
    }
    body.dark-mode .chatbox-input-area {
        background: #1a1a2e;
        border-color: rgba(255,255,255,0.05);
    }
    body.dark-mode #chatbox-input {
        background: #16213e;
        border-color: rgba(255,255,255,0.1);
        color: #e0e0e0;
    }
    body.dark-mode #chatbox-input:focus {
        border-color: #667eea;
        background: #1a1a2e;
    }
    body.dark-mode .chat-product-card {
        background: #1a1a2e;
        box-shadow: 0 2px 12px rgba(0,0,0,0.3);
    }
    body.dark-mode .chat-product-card img { background: #16213e; }
    body.dark-mode .chat-product-name { color: #e0e0e0; }
    body.dark-mode .chat-product-brand { color: #666; }

    /* ========== RESPONSIVE ========== */
    @media (max-width: 480px) {
        #chatbox-window {
            width: calc(100vw - 20px);
            height: calc(100vh - 120px);
            right: 10px;
            bottom: 80px;
            border-radius: 16px;
        }
        #chatbox-toggle {
            bottom: 16px;
            right: 16px;
            width: 52px;
            height: 52px;
            font-size: 20px;
        }
    }
</style>

<script>
    let chatboxOpen = false;
    const CHAT_HISTORY_KEY = 'shopwatch_chat_history';
    const MAX_HISTORY = 50; // Max messages to keep

    // ===== HISTORY FUNCTIONS =====
    function saveChatHistory() {
        const container = document.getElementById('chatbox-messages');
        const messages = [];
        container.querySelectorAll('.chat-msg').forEach(msg => {
            const isUser = msg.classList.contains('user-msg');
            const bubble = msg.querySelector('.msg-bubble');
            const time = msg.querySelector('.msg-time');
            if (!bubble) return;
            
            // Save raw data
            const entry = {
                sender: isUser ? 'user' : 'bot',
                html: bubble.innerHTML,
                time: time ? time.textContent : ''
            };
            messages.push(entry);
        });
        // Keep only last MAX_HISTORY messages
        const toSave = messages.slice(-MAX_HISTORY);
        localStorage.setItem(CHAT_HISTORY_KEY, JSON.stringify(toSave));
    }

    function loadChatHistory() {
        const saved = localStorage.getItem(CHAT_HISTORY_KEY);
        if (!saved) return false;
        
        try {
            const messages = JSON.parse(saved);
            if (!messages || messages.length === 0) return false;

            const container = document.getElementById('chatbox-messages');
            // Clear the default welcome message
            container.innerHTML = '';

            messages.forEach(entry => {
                const msgDiv = document.createElement('div');
                msgDiv.className = 'chat-msg ' + (entry.sender === 'user' ? 'user-msg' : 'bot-msg');
                
                let avatarIcon = entry.sender === 'user' ? 'fa-user' : 'fa-robot';
                
                msgDiv.innerHTML = 
                    '<div class="msg-avatar"><i class="fa-solid ' + avatarIcon + '"></i></div>' +
                    '<div class="msg-content">' +
                        '<div class="msg-bubble">' + entry.html + '</div>' +
                        '<div class="msg-time">' + entry.time + '</div>' +
                    '</div>';
                
                // No animation for restored messages
                msgDiv.style.animation = 'none';
                container.appendChild(msgDiv);
            });

            // Scroll to bottom
            container.scrollTop = container.scrollHeight;
            return true;
        } catch (e) {
            console.error('Error loading chat history:', e);
            return false;
        }
    }

    function clearChatHistory() {
        localStorage.removeItem(CHAT_HISTORY_KEY);
        const container = document.getElementById('chatbox-messages');
        container.innerHTML = 
            '<div class="chat-msg bot-msg">' +
                '<div class="msg-avatar"><i class="fa-solid fa-robot"></i></div>' +
                '<div class="msg-content">' +
                    '<div class="msg-bubble">Xin chào! 👋 Mình là trợ lý ảo của <strong>ShopWatch</strong>. Mình có thể giúp bạn tìm đồng hồ, xem giá, hoặc giải đáp thắc mắc. Hãy hỏi mình nhé! 😊</div>' +
                    '<div class="msg-time">Trợ lý ảo</div>' +
                '</div>' +
            '</div>';
        // Show suggestions again
        document.getElementById('chatbox-suggestions').style.display = 'flex';
    }

    // Load history on page load
    document.addEventListener('DOMContentLoaded', function() {
        const hasHistory = loadChatHistory();
        if (hasHistory) {
            // Hide suggestions if there's existing chat history
            document.getElementById('chatbox-suggestions').style.display = 'none';
        }
    });

    // ===== CHATBOX TOGGLE =====
    function toggleChatbox() {
        const win = document.getElementById('chatbox-window');
        const icon = document.getElementById('chatbox-toggle-icon');
        chatboxOpen = !chatboxOpen;

        if (chatboxOpen) {
            win.style.display = 'flex';
            void win.offsetHeight;
            win.classList.add('open');
            icon.className = 'fa-solid fa-xmark';
            document.getElementById('chatbox-input').focus();
            // Scroll to bottom when opening
            const container = document.getElementById('chatbox-messages');
            container.scrollTop = container.scrollHeight;
        } else {
            win.classList.remove('open');
            icon.className = 'fa-solid fa-comments';
            setTimeout(() => { win.style.display = 'none'; }, 300);
        }
    }

    function sendSuggestion(text) {
        document.getElementById('chatbox-input').value = text;
        sendChatMessage();
        document.getElementById('chatbox-suggestions').style.display = 'none';
    }

    function sendChatMessage() {
        const input = document.getElementById('chatbox-input');
        const message = input.value.trim();
        if (!message) return;

        appendMessage(message, 'user');
        input.value = '';
        showTyping();

        fetch('chat', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ message: message })
        })
        .then(res => res.json())
        .then(data => {
            removeTyping();
            appendMessage(data.reply, 'bot', data.products);
        })
        .catch(err => {
            removeTyping();
            appendMessage('Xin lỗi, có lỗi xảy ra. Vui lòng thử lại! 😅', 'bot');
        });
    }

    function appendMessage(text, sender, products) {
        const container = document.getElementById('chatbox-messages');
        const msgDiv = document.createElement('div');
        msgDiv.className = 'chat-msg ' + (sender === 'user' ? 'user-msg' : 'bot-msg');

        const now = new Date();
        const timeStr = now.getHours().toString().padStart(2, '0') + ':' + now.getMinutes().toString().padStart(2, '0');

        let avatarIcon = sender === 'user' ? 'fa-user' : 'fa-robot';
        let productCards = '';

        if (products && products.length > 0) {
            productCards = '<div class="chat-products">';
            products.forEach(p => {
                let priceHtml = '<span class="chat-product-price">' + p.priceFormatted + '</span>';
                if (p.originalPriceFormatted) {
                    priceHtml += '<span class="chat-product-old-price">' + p.originalPriceFormatted + '</span>';
                    priceHtml += '<div><span class="chat-product-discount">-' + p.discount + '%</span></div>';
                }
                productCards += 
                    '<a href="detail?pid=' + p.id + '" class="chat-product-card">' +
                        '<img src="' + p.imageUrl + '" alt="' + escapeHtml(p.name) + '">' +
                        '<div class="chat-product-info">' +
                            '<div class="chat-product-brand">' + escapeHtml(p.brand) + '</div>' +
                            '<div class="chat-product-name">' + escapeHtml(p.name) + '</div>' +
                            priceHtml +
                        '</div>' +
                    '</a>';
            });
            productCards += '</div>';
        }

        // For bot messages, convert \n to <br> for line breaks
        let displayText = escapeHtml(text);
        if (sender === 'bot') {
            displayText = displayText.replace(/\\n/g, '<br>');
        }

        msgDiv.innerHTML = 
            '<div class="msg-avatar"><i class="fa-solid ' + avatarIcon + '"></i></div>' +
            '<div class="msg-content">' +
                '<div class="msg-bubble">' + displayText + productCards + '</div>' +
                '<div class="msg-time">' + timeStr + '</div>' +
            '</div>';

        container.appendChild(msgDiv);
        container.scrollTop = container.scrollHeight;

        // Save to localStorage after each message
        saveChatHistory();
    }

    function showTyping() {
        const container = document.getElementById('chatbox-messages');
        const typingDiv = document.createElement('div');
        typingDiv.className = 'chat-msg bot-msg';
        typingDiv.id = 'typing-indicator';
        typingDiv.innerHTML = 
            '<div class="msg-avatar"><i class="fa-solid fa-robot"></i></div>' +
            '<div class="msg-content">' +
                '<div class="msg-bubble">' +
                    '<div class="typing-indicator"><span></span><span></span><span></span></div>' +
                '</div>' +
            '</div>';
        container.appendChild(typingDiv);
        container.scrollTop = container.scrollHeight;
    }

    function removeTyping() {
        const typing = document.getElementById('typing-indicator');
        if (typing) typing.remove();
    }

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
</script>
