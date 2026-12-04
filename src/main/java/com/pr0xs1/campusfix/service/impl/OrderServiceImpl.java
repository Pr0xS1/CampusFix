package com.pr0xs1.campusfix.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pr0xs1.campusfix.common.BaseContext;
import com.pr0xs1.campusfix.exception.BusinessException;
import com.pr0xs1.campusfix.mapper.BuildingMapper;
import com.pr0xs1.campusfix.mapper.OrderMapper;
import com.pr0xs1.campusfix.mapper.RepairFlowMapper;
import com.pr0xs1.campusfix.pojo.Building;
import com.pr0xs1.campusfix.pojo.DuplicateCheckVO;
import com.pr0xs1.campusfix.pojo.FlowVO;
import com.pr0xs1.campusfix.pojo.OrderDetailVO;
import com.pr0xs1.campusfix.pojo.OrderFormParam;
import com.pr0xs1.campusfix.pojo.OrderQueryParam;
import com.pr0xs1.campusfix.pojo.OrderVO;
import com.pr0xs1.campusfix.pojo.PageResult;
import com.pr0xs1.campusfix.pojo.RepairOrder;
import com.pr0xs1.campusfix.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private static final int ROLE_ADMIN = 1;
    private static final int ROLE_REPAIRMAN = 2;
    private static final int ROLE_REPORTER = 3;

    /** 待派单 */
    private static final int STATUS_PENDING = 0;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private RepairFlowMapper flowMapper;

    @Autowired
    private BuildingMapper buildingMapper;

    @Override
    public PageResult pageQuery(OrderQueryParam param) {
        if (param.getOrderNo() != null) {
            param.setOrderNo(param.getOrderNo().trim());
        }
        if (param.getReporterPhone() != null) {
            param.setReporterPhone(param.getReporterPhone().trim());
        }

        // endTime 只传日期时补到当天最后一秒。
        // 不补的话 <= '2026-11-30' 等价于 <= '2026-11-30 00:00:00'，当天整天都查不到
        if (param.getEndTime() != null) {
            String end = param.getEndTime().trim();
            if (end.length() == 10) {
                end = end + " 23:59:59";
            }
            param.setEndTime(end.isEmpty() ? null : end);
        }
        if (param.getBeginTime() != null) {
            String begin = param.getBeginTime().trim();
            param.setBeginTime(begin.isEmpty() ? null : begin);
        }

        // 数据权限：把"当前用户能看哪些单"翻译成 SQL 条件
        applyDataScope(param);

        Integer page = param.getPage();
        Integer pageSize = param.getPageSize();
        page = (page == null || page < 1) ? 1 : page;
        pageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;

        PageHelper.startPage(page, pageSize);
        List<OrderVO> rows = orderMapper.list(param);
        PageInfo<OrderVO> info = new PageInfo<>(rows);
        return new PageResult(info.getTotal(), info.getList());
    }

    @Override
    public OrderDetailVO getById(Long id) {
        if (id == null) {
            throw new BusinessException("报修单 id 不能为空");
        }
        RepairOrder order = orderMapper.getById(id);
        if (order == null) {
            throw new BusinessException("报修单不存在");
        }
        checkAccess(order, "查看");

        OrderDetailVO detail = orderMapper.getDetailById(id);
        // 详情内嵌流转记录：抽屉一打开就要上半截描述 + 下半截时间轴，分两次请求会闪一下
        detail.setFlows(flowMapper.listByOrderId(id));
        return detail;
    }

    @Override
    @Transactional
    public Long submit(OrderFormParam param) {
        if (param == null) {
            throw new BusinessException("请求参数不能为空");
        }
        validateForCreate(param);

        RepairOrder order = new RepairOrder();
        order.setReporterName(trimToNull(param.getReporterName()));
        order.setReporterPhone(trimToNull(param.getReporterPhone()));
        order.setReporterType(param.getReporterType() == null ? 1 : param.getReporterType());
        order.setBuildingId(param.getBuildingId());
        order.setLocation(trimToNull(param.getLocation()));
        order.setCategory(param.getCategory());
        order.setUrgency(param.getUrgency() == null ? 1 : param.getUrgency());
        order.setDescription(trimToNull(param.getDescription()));
        order.setImages(joinImages(param.getImages()));
        order.setStatus(STATUS_PENDING);
        order.setCreatorId(BaseContext.getEmpId());

        insertWithRetry(order);

        // 写第一条流转记录。必须和插主表在同一个事务里：
        // 插了单却没写 SUBMIT，时间轴第一格就空了，事后也补不回来
        FlowVO flow = new FlowVO();
        flow.setOrderId(order.getId());
        flow.setAction("SUBMIT");
        flow.setFromStatus(null);
        flow.setToStatus(STATUS_PENDING);
        flow.setOperatorId(BaseContext.getEmpId());
        flow.setOperatorName(order.getReporterName());
        flow.setContent("提交报修");
        flowMapper.insert(flow);

        return order.getId();
    }

    @Override
    public DuplicateCheckVO checkDuplicate(Integer buildingId, String location, Integer category) {
        if (buildingId == null) {
            throw new BusinessException("楼宇不能为空");
        }
        String loc = trimToNull(location);
        if (loc == null) {
            throw new BusinessException("报修位置不能为空");
        }
        if (category == null) {
            throw new BusinessException("报修类型不能为空");
        }

        DuplicateCheckVO hit = orderMapper.checkDuplicate(buildingId, loc, category);
        if (hit == null) {
            hit = new DuplicateCheckVO();
            hit.setDuplicated(false);
        } else {
            hit.setDuplicated(true);
        }
        return hit;
    }

    @Override
    public void update(Long id, OrderFormParam param) {
        if (id == null) {
            throw new BusinessException("报修单 id 不能为空");
        }
        if (param == null) {
            throw new BusinessException("请求参数不能为空");
        }

        RepairOrder order = orderMapper.getById(id);
        if (order == null) {
            throw new BusinessException("报修单不存在");
        }

        // 只有待派单能改：派单之后再改位置和类型，维修工会跑错地方，
        // 而且已经产生的流转记录会对不上
        if (order.getStatus() != STATUS_PENDING) {
            throw new BusinessException("只有待派单的报修单可以修改");
        }

        checkAccess(order, "修改");
        validateEditable(param);

        RepairOrder update = new RepairOrder();
        update.setId(id);
        update.setLocation(trimToNull(param.getLocation()));
        update.setCategory(param.getCategory());
        update.setUrgency(param.getUrgency() == null ? 1 : param.getUrgency());
        update.setDescription(trimToNull(param.getDescription()));
        update.setImages(joinImages(param.getImages()));

        int rows = orderMapper.update(update);
        if (rows == 0) {
            throw new BusinessException("报修单不存在或已被删除");
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            throw new BusinessException("报修单 id 不能为空");
        }

        RepairOrder order = orderMapper.getById(id);
        if (order == null) {
            throw new BusinessException("报修单不存在");
        }

        Integer role = BaseContext.getRole();
        if (role != null && role != ROLE_ADMIN) {
            throw new BusinessException("只有管理员可以删除报修单");
        }

        int rows = orderMapper.logicDelete(id);
        if (rows == 0) {
            throw new BusinessException("报修单不存在或已被删除");
        }

        // repair_flow 不跟着删：
        // 1) 表里没有 is_deleted，物理删会丢掉审计凭证；
        // 2) 主表逻辑删除后，列表和详情都按 is_deleted 过滤，流转记录自然查不出来。
        // 单号也不回收，删掉的单号继续占位，避免新单号撞上历史单号。
    }

    @Override
    public List<FlowVO> listFlows(Long id) {
        if (id == null) {
            throw new BusinessException("报修单 id 不能为空");
        }
        RepairOrder order = orderMapper.getById(id);
        if (order == null) {
            throw new BusinessException("报修单不存在");
        }
        checkAccess(order, "查看");
        return flowMapper.listByOrderId(id);
    }

    /**
     * 数据权限：把"当前用户能看哪些单"翻译成 SQL 条件
     * <p>
     * 管理员看全部；维修工只看派给自己的；报修人只看自己提交的。
     * 前端传的 handlerId 对维修工无效——会被这里直接覆盖掉，否则改个参数就能看到别人的单。
     */
    private void applyDataScope(OrderQueryParam param) {
        Integer empId = BaseContext.getEmpId();
        Integer role = BaseContext.getRole();

        if (role == null) {
            // 拦截器已经保证受保护接口一定有登录态，走到这里只有一种可能：
            // 某个接口被排除在拦截器之外却又调了这里。按未登录处理，
            // 别像 JWT 接入前那样直接放行——那等于把全量数据裸奔
            throw new BusinessException("未登录，请先登录");
        }
        if (empId == null) {
            throw new BusinessException("未获取到当前登录用户，请先登录");
        }

        if (role == ROLE_ADMIN) {
            if (param.getOnlyMine() != null && param.getOnlyMine() == 1) {
                param.setMineEmpId(empId);
            }
        } else if (role == ROLE_REPAIRMAN) {
            param.setHandlerId(empId);
            param.setCreatorId(null);
            param.setMineEmpId(null);
        } else if (role == ROLE_REPORTER) {
            param.setCreatorId(empId);
            param.setHandlerId(null);
            param.setMineEmpId(null);
        }
    }

    /**
     * 单条数据的归属校验，用于详情 / 修改 / 查流转记录
     */
    private void checkAccess(RepairOrder order, String action) {
        Integer empId = BaseContext.getEmpId();
        Integer role = BaseContext.getRole();
        if (role == null || empId == null) {
            // 同 applyDataScope：没有身份一律拒绝，不再"放行方便调试"
            throw new BusinessException("未登录，请先登录");
        }
        if (role == ROLE_ADMIN) {
            return;
        }
        if (role == ROLE_REPAIRMAN && empId.equals(order.getHandlerId())) {
            return;
        }
        if (role == ROLE_REPORTER && empId.equals(order.getCreatorId())) {
            return;
        }
        throw new BusinessException("无权" + action + "该报修单");
    }

    /**
     * 单号：BN + yyyyMMdd + 4 位当日流水
     * <p>
     * 并发下两个人可能算出同一个流水号，靠 order_no 唯一索引兜底：
     * 捕获 DuplicateKeyException 后重新数一次再试，还不成就明确报错，不无限重试。
     */
    private void insertWithRetry(RepairOrder order) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            order.setOrderNo(nextOrderNo());
            try {
                orderMapper.insert(order);
                return;
            } catch (DuplicateKeyException e) {
                if (attempt == 2) {
                    throw new BusinessException("报修单号生成冲突，请稍后重试");
                }
            }
        }
    }

    private String nextOrderNo() {
        String prefix = "BN" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        Long used = orderMapper.countByOrderNoPrefix(prefix);
        long next = (used == null ? 0L : used) + 1;
        return prefix + String.format("%04d", next);
    }

    /** 提交报修的校验：报修人信息 + 楼宇，再加上可编辑字段 */
    private void validateForCreate(OrderFormParam param) {
        String reporterName = trimToNull(param.getReporterName());
        if (reporterName == null) {
            throw new BusinessException("报修人姓名不能为空");
        }
        if (reporterName.length() > 20) {
            throw new BusinessException("报修人姓名最长 20 个字符");
        }

        String phone = trimToNull(param.getReporterPhone());
        if (phone == null) {
            throw new BusinessException("报修人电话不能为空");
        }
        if (!phone.matches("^1\\d{10}$")) {
            throw new BusinessException("手机号格式不正确，应为 1 开头的 11 位数字");
        }

        if (param.getBuildingId() == null) {
            throw new BusinessException("报修楼宇不能为空");
        }
        Building building = buildingMapper.getById(param.getBuildingId());
        if (building == null) {
            throw new BusinessException("报修楼宇不存在");
        }
        if (building.getStatus() != null && building.getStatus() != 1) {
            throw new BusinessException("该楼宇已停用，不能报修");
        }

        Integer reporterType = param.getReporterType();
        if (reporterType != null && (reporterType < 1 || reporterType > 3)) {
            throw new BusinessException("报修人类型只能是 1（学生）、2（教职工）、3（其他）");
        }

        validateEditable(param);
    }

    /** 提交与修改共用的可编辑字段校验 */
    private void validateEditable(OrderFormParam param) {
        String location = trimToNull(param.getLocation());
        if (location == null) {
            throw new BusinessException("报修位置不能为空");
        }
        if (location.length() > 100) {
            throw new BusinessException("报修位置最长 100 个字符");
        }

        if (param.getCategory() == null) {
            throw new BusinessException("报修类型不能为空");
        }
        if (param.getCategory() < 1 || param.getCategory() > 6) {
            throw new BusinessException("报修类型只能是 1~6");
        }

        int urgency = param.getUrgency() == null ? 1 : param.getUrgency();
        if (urgency != 1 && urgency != 2) {
            throw new BusinessException("紧急程度只能是 1（普通）或 2（紧急）");
        }

        String description = trimToNull(param.getDescription());
        if (description == null) {
            throw new BusinessException("问题描述不能为空");
        }
        if (description.length() < 5 || description.length() > 500) {
            throw new BusinessException("问题描述必须是 5~500 个字符");
        }
        // 紧急单要求描述更具体："坏了，快来"这种描述派单的人没法判断
        if (urgency == 2 && description.length() < 10) {
            throw new BusinessException("紧急单的问题描述至少 10 个字符");
        }

        List<String> images = param.getImages();
        if (images != null) {
            if (images.size() > 6) {
                throw new BusinessException("最多上传 6 张图片");
            }
            if (String.join(",", images).length() > 1000) {
                throw new BusinessException("图片地址总长度超出限制，请减少图片数量");
            }
        }
    }

    /** 图片数组转库里的逗号串；空数组存 null，不存空串 */
    private String joinImages(List<String> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        return String.join(",", images);
    }

    /** 去首尾空格，空串转 null */
    private String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
