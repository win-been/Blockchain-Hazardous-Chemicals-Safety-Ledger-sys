// SPDX-License-Identifier: MIT
pragma solidity ^0.4.25;
pragma experimental ABIEncoderV2;

contract FarmTrace {

    struct Product {
        string productId;
        string productName;
        string category;
        string origin;
        string farmerId;
        uint256 createTime;
        uint8 status; // 0-创建 1-种植 2-采摘 3-加工 4-质检 5-物流 6-销售
    }

    struct TraceRecord {
        string productId;
        string operator;
        string role;
        string action;
        string data;
        uint256 timestamp;
    }

    mapping(string => Product) private products;
    mapping(string => TraceRecord[]) private traceRecords;
    string[] private productIds;

    event ProductCreated(string productId, string productName, string farmerId, uint256 timestamp);
    event TraceAdded(string productId, string role, string action, uint256 timestamp);

    function createProduct(
        string memory _productId,
        string memory _productName,
        string memory _category,
        string memory _origin,
        string memory _farmerId
    ) public {
        require(bytes(products[_productId].productId).length == 0, "Product already exists");

        products[_productId] = Product({
            productId: _productId,
            productName: _productName,
            category: _category,
            origin: _origin,
            farmerId: _farmerId,
            createTime: now,
            status: 0
        });
        productIds.push(_productId);

        TraceRecord memory record = TraceRecord({
            productId: _productId,
            operator: _farmerId,
            role: "farmer",
            action: "create",
            data: _productName,
            timestamp: now
        });
        traceRecords[_productId].push(record);

        emit ProductCreated(_productId, _productName, _farmerId, now);
    }

    function addTraceInfo(
        string memory _productId,
        string memory _operator,
        string memory _role,
        string memory _action,
        string memory _data,
        uint8 _newStatus
    ) public {
        require(bytes(products[_productId].productId).length != 0, "Product does not exist");

        products[_productId].status = _newStatus;

        TraceRecord memory record = TraceRecord({
            productId: _productId,
            operator: _operator,
            role: _role,
            action: _action,
            data: _data,
            timestamp: now
        });
        traceRecords[_productId].push(record);

        emit TraceAdded(_productId, _role, _action, now);
    }

    function getProduct(string memory _productId) public view returns (
        string memory productId,
        string memory productName,
        string memory category,
        string memory origin,
        string memory farmerId,
        uint256 createTime,
        uint8 status
    ) {
        require(bytes(products[_productId].productId).length != 0, "Product does not exist");
        Product memory p = products[_productId];
        return (p.productId, p.productName, p.category, p.origin, p.farmerId, p.createTime, p.status);
    }

    function getTraceRecords(string memory _productId) public view returns (
        string[] memory operators,
        string[] memory roles,
        string[] memory actions,
        string[] memory datas,
        uint256[] memory timestamps
    ) {
        require(bytes(products[_productId].productId).length != 0, "Product does not exist");
        TraceRecord[] memory records = traceRecords[_productId];
        uint256 len = records.length;

        operators = new string[](len);
        roles = new string[](len);
        actions = new string[](len);
        datas = new string[](len);
        timestamps = new uint256[](len);

        for (uint256 i = 0; i < len; i++) {
            operators[i] = records[i].operator;
            roles[i] = records[i].role;
            actions[i] = records[i].action;
            datas[i] = records[i].data;
            timestamps[i] = records[i].timestamp;
        }
    }

    function getTraceCount(string memory _productId) public view returns (uint256) {
        return traceRecords[_productId].length;
    }

    function getProductCount() public view returns (uint256) {
        return productIds.length;
    }

    function getProductIdByIndex(uint256 _index) public view returns (string memory) {
        require(_index < productIds.length, "Index out of bounds");
        return productIds[_index];
    }
}
