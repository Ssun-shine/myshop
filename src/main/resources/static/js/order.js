function order() {
    console.log("order() called");

    const token = $("meta[name='_csrf']").attr("content");
    const header = $("meta[name='_csrf_header']").attr("content");

    const data = {
        itemId: $("#itemId").val(),
        count: parseInt($("#count").val(), 10)
    };

    $.ajax({
        url: "/order",  // 결제 준비 + 주문 생성 API
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(data),
        beforeSend: function(xhr){
            xhr.setRequestHeader(header, token);
        },
        success: function(orderId){
            console.log("주문 생성 성공, 주문 ID:", orderId);

            // 2단계: 카카오페이 결제 준비
            initiateKakaoPayment(orderId, token, header);
        },
        error: function(jqXHR){
            if(jqXHR.status === 401){
                alert('로그인 후 이용해주세요');
                location.href = "/members/login";
            } else {
                alert(jqXHR.responseText);
            }
        }
    });
}
function initiateKakaoPayment(orderId, token, header) {
    console.log("카카오페이 결제 준비 시작, 주문 ID:", orderId);

    const paymentData = "orderId=" + encodeURIComponent(orderId);

    $.ajax({
        url: "/kakaoPayReady",
        type: "POST",
        contentType: "application/x-www-form-urlencoded", // ✅ 변경!
        data: paymentData,                                 // ✅ 변경!
        beforeSend: function(xhr){
            xhr.setRequestHeader(header, token);
        },
        success: function(response){
            console.log("카카오페이 결제 준비 성공:", response);
            if(response.next_redirect_pc_url) {
                location.href = response.next_redirect_pc_url;
            } else {
                alert("결제 준비 중 오류가 발생했습니다.");
            }
        },
        error: function(jqXHR){
            console.error("카카오페이 결제 준비 실패:", jqXHR);
            alert("결제 준비 실패: " + jqXHR.responseText);
        }
    });
}
