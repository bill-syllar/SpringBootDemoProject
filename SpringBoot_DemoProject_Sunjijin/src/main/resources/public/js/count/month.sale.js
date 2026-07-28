layui.use(['table','laydate','layer',"form"],function(){
    var layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        laydate = layui.laydate,
        table = layui.table;

    // 生成初始月份值
    var initStartDate = getBeforeMonth(-5);
    var initEndDate = getBeforeMonth(0);

    // 渲染日期选择器
    laydate.render({
        elem: '#startDate',
        type: 'month',
        value: initStartDate
    });
    laydate.render({
        elem: '#endDate',
        type: 'month',
        value: initEndDate
    });

    // 渲染表格，关键：初始化时就把参数带上去
    var tableIns = table.render({
        elem: '#monthSale',
        url: ctx + "/sale/countSaleByMonth",
        where: {               // ← 加上这行
            begin: initStartDate,
            end: initEndDate
        },
        cellMinWidth: 95,
        height: "auto",
        toolbar: "#toolbarDemo",
        totalRow: true,
        id: "monthSaleTable",
        cols: [[
            {field: "date", title:'销售日期', align:'center', totalRowText: '合计（￥）'},
            {field: 'amountCost', title: '成本金额(￥)', minWidth:80, align:"center", totalRow: true},
            {field: 'amountSale', title: '销售金额（￥）', minWidth:80, align:'center', totalRow: true},
            {field: 'amountProfit', title: '盈利金额(￥)', align:'center', minWidth:80, totalRow: true}
        ]]
    });

    // 搜索按钮
    $(".search_btn").on("click", function(){
        var startDate = $("input[name='startDate']").val();
        var endDate = $("input[name='endDate']").val();
        table.reload("monthSaleTable", {
            where: {
                begin: startDate,
                end: endDate
            }
        });
    });

    function getBeforeMonth(n){
        var date = new Date();
        date.setMonth(date.getMonth() + n);
        var year = date.getFullYear();
        var month = date.getMonth() + 1;
        return year + '-' + (month < 10 ? '0' + month : month);
    }
});