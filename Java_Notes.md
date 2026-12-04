public void fillAll(Collection<UserResponse> responses)
    Collection<UserResponse>   =>   Một tập hợp chứa các đối tượng UserResponse
    responses  =>  Tên biến nhận tập hợp được truyền vào

Java có một số kiểu tập hợp phổ biến:
    List<UserResponse>: danh sách các đối tượng, có thứ tự và có thể chứa phần tử trùng lặp.
    Set<UserResponse>: tập hợp không chứa các phần tử trùng lặp theo quy tắc xác định bởi equals() và hashCode().
    Collection<UserResponse>: kiểu giao diện tổng quát hơn, có thể nhận cả List và Set.

Map<Long, List<Long>> roleIdsByUser = userRoleRepository.findByUserIdIn(userIds).stream().collect(
Collectors.groupingBy(UserRole::getUserId, Collectors.mapping(UserRole::getRoleId, Collectors.toList()))
);
    Map: lưu dữ liệu theo cặp key → value.
    Long: kiểu dữ liệu của key.
    List<Long>: kiểu dữ liệu của value, tức là một danh sách các số Long.

    collect() là một phương thức của Stream, dùng để gom các phần tử đã xử lý thành một kết quả cuối cùng.
    Collectors là một class tiện ích có sẵn trong Java, cung cấp các cách thu gom dữ liệu cho phương thức collect().

    Cách dùng:
    Collectors.toList()   =>   Gom thành List
    Collectors.toSet()    =>   Gom thành Set
    Collectors.groupingBy(...)   =>   Phân nhóm các phần tử
    Collectors.mapping(...)   =>   Chuyển đổi phần tử trước khi thu gom