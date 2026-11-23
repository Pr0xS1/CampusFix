package com.pr0xs1.campusfix.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pr0xs1.campusfix.common.BaseContext;
import com.pr0xs1.campusfix.exception.BusinessException;
import com.pr0xs1.campusfix.mapper.DeptMapper;
import com.pr0xs1.campusfix.mapper.EmpMapper;
import com.pr0xs1.campusfix.pojo.BatchDeleteResult;
import com.pr0xs1.campusfix.pojo.Emp;
import com.pr0xs1.campusfix.pojo.EmpDetailVO;
import com.pr0xs1.campusfix.pojo.EmpOptionVO;
import com.pr0xs1.campusfix.pojo.EmpQueryParam;
import com.pr0xs1.campusfix.pojo.EmpVO;
import com.pr0xs1.campusfix.pojo.PageResult;
import com.pr0xs1.campusfix.pojo.PasswordParam;
import com.pr0xs1.campusfix.service.EmpService;
import com.pr0xs1.campusfix.util.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class EmpServiceImpl implements EmpService {

    /** 不传密码时的默认值，和种子账号保持一致 */
    private static final String DEFAULT_PASSWORD = "123456";

    /** 角色：1 管理员　2 维修工　3 报修人 */
    private static final int ROLE_ADMIN = 1;
    private static final int ROLE_REPAIRMAN = 2;

    @Autowired
    private EmpMapper empMapper;

    @Autowired
    private DeptMapper deptMapper;

    @Override
    public PageResult pageQuery(EmpQueryParam param) {
        // 动态 SQL 用 <if> 判空，不用把 null 转空串；但空格必须去掉，
        // 否则 LIKE '%  李  %' 一条都查不到
        if (param.getName() != null) {
            param.setName(param.getName().trim());
        }

        // 不传角色时默认只查维修工（role = 2），管理员和报修人不混进列表
        if (param.getRole() == null) {
            param.setRole(ROLE_REPAIRMAN);
        }

        Integer page = param.getPage();
        Integer pageSize = param.getPageSize();
        page = (page == null || page < 1) ? 1 : page;
        pageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;

        // PageHelper 用 ThreadLocal 传分页参数：startPage 之后必须紧跟这一条查询，
        // 中间不能插任何其他 SQL，否则参数会被那条 SQL 吃掉，列表变成全表
        PageHelper.startPage(page, pageSize);
        List<EmpVO> rows = empMapper.list(param);
        PageInfo<EmpVO> info = new PageInfo<>(rows);   // 必须包 mapper 原样的 List，total 才准
        return new PageResult(info.getTotal(), info.getList());
    }

    @Override
    public EmpDetailVO getById(Integer id) {
        if (id == null) {
            throw new BusinessException("维修工 id 不能为空");
        }
        EmpDetailVO detail = empMapper.getDetailById(id);
        if (detail == null) {
            throw new BusinessException("维修工不存在");
        }
        return detail;
    }

    @Override
    public void add(Emp emp) {
        if (emp == null) {
            throw new BusinessException("请求参数不能为空");
        }

        // ---------- 1. 字段校验（含"非维修工清空工种/班组"）----------
        validateFields(emp, true);

        // ---------- 2. 密码：不传默认 123456，统一 MD5 ----------
        String rawPassword = blankToNull(emp.getPassword());
        if (rawPassword == null) {
            rawPassword = DEFAULT_PASSWORD;
        }
        checkPasswordLength(rawPassword);
        emp.setPassword(Md5Util.encode(rawPassword));

        // ---------- 3. 用户名唯一（新增时排除 id 传 null）----------
        Long sameName = empMapper.countByUsername(emp.getUsername(), null);
        if (sameName != null && sameName > 0) {
            throw new BusinessException("用户名「" + emp.getUsername() + "」已存在");
        }

        // ---------- 4. 插入 ----------
        try {
            empMapper.insert(emp);
        } catch (DuplicateKeyException e) {
            // 并发下两个请求同时过了上面的检查，由唯一索引兜住
            throw new BusinessException("用户名「" + emp.getUsername() + "」已存在");
        }
    }

    @Override
    public void update(Emp emp) {
        if (emp == null || emp.getId() == null) {
            throw new BusinessException("维修工 id 不能为空");
        }

        // ---------- 1. 存在性 ----------
        Emp exists = empMapper.getById(emp.getId());
        if (exists == null) {
            throw new BusinessException("维修工不存在");
        }

        // ---------- 2. 字段校验 ----------
        validateFields(emp, false);

        // ---------- 3. 密码：留空表示不修改 ----------
        // 这里必须显式置 null，XML 里的 <if> 才会跳过 password 字段；
        // 不置的话空串会被拼进 SET，密码直接变成空串
        String rawPassword = blankToNull(emp.getPassword());
        if (rawPassword == null) {
            emp.setPassword(null);
        } else {
            checkPasswordLength(rawPassword);
            emp.setPassword(Md5Util.encode(rawPassword));
        }

        // ---------- 4. 用户名唯一：必须排除自身 ----------
        Long sameName = empMapper.countByUsername(emp.getUsername(), emp.getId());
        if (sameName != null && sameName > 0) {
            throw new BusinessException("用户名「" + emp.getUsername() + "」已存在");
        }

        // ---------- 5. 执行更新 ----------
        int rows;
        try {
            rows = empMapper.update(emp);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("用户名「" + emp.getUsername() + "」已存在");
        }
        if (rows == 0) {
            // 上面查到还在，update 却一行没动，说明这几毫秒内被删了
            throw new BusinessException("维修工不存在或已被删除");
        }
    }

    @Override
    public void deleteById(Integer id) {
        if (id == null) {
            throw new BusinessException("维修工 id 不能为空");
        }

        Emp emp = empMapper.getById(id);
        if (emp == null) {
            throw new BusinessException("维修工不存在");
        }

        // 删自己会导致当前会话立刻失效，直接拦掉
        Integer currentEmpId = BaseContext.getEmpId();
        if (currentEmpId != null && currentEmpId.equals(id)) {
            throw new BusinessException("不能删除当前登录账号");
        }

        // 手上有没做完的单就不能删，否则这些单的 handler_id 指向一个不存在的员工
        Long unfinished = empMapper.countUnfinishedOrders(id);
        if (unfinished != null && unfinished > 0) {
            throw new BusinessException("该维修工还有 " + unfinished + " 条未完结工单，不能删除");
        }

        empMapper.deleteById(id);
    }

    @Override
    public BatchDeleteResult deleteBatch(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的维修工");
        }

        int success = 0;
        List<Integer> failedIds = new ArrayList<>();
        for (Integer id : ids) {
            try {
                deleteById(id);
                success++;
            } catch (BusinessException e) {
                // 单条失败不中断整批，把失败的 id 收集起来一起返回
                failedIds.add(id);
            }
        }
        return new BatchDeleteResult(success, failedIds.size(), failedIds);
    }

    @Override
    public void updatePassword(Integer id, PasswordParam param) {
        if (id == null) {
            throw new BusinessException("维修工 id 不能为空");
        }
        if (param == null) {
            throw new BusinessException("请求参数不能为空");
        }

        Emp emp = empMapper.getById(id);
        if (emp == null) {
            throw new BusinessException("维修工不存在");
        }

        // ---------- 1. 权限：本人或管理员 ----------
        Integer currentEmpId = BaseContext.getEmpId();
        if (currentEmpId == null) {
            throw new BusinessException("未获取到当前登录用户，请先登录");
        }
        boolean isSelf = currentEmpId.equals(id);
        boolean isAdmin = BaseContext.getRole() != null && BaseContext.getRole() == ROLE_ADMIN;
        if (!isSelf && !isAdmin) {
            throw new BusinessException("无权修改他人密码");
        }

        // ---------- 2. 原密码 ----------
        String oldPassword = param.getOldPassword();
        if (isSelf) {
            // 本人改密码必须知道原密码，否则会话被盗后可以静默改密
            if (blankToNull(oldPassword) == null) {
                throw new BusinessException("原密码不能为空");
            }
            if (!Md5Util.matches(oldPassword, emp.getPassword())) {
                throw new BusinessException("原密码错误");
            }
        } else if (blankToNull(oldPassword) != null && !Md5Util.matches(oldPassword, emp.getPassword())) {
            // 管理员重置他人密码不强制要求原密码（重置的语义就是"忘了密码"），
            // 但如果前端传了就一并校验
            throw new BusinessException("原密码错误");
        }

        // ---------- 3. 新密码 ----------
        String newPassword = param.getNewPassword();
        if (blankToNull(newPassword) == null) {
            throw new BusinessException("新密码不能为空");
        }
        checkPasswordLength(newPassword);
        if (newPassword.equals(oldPassword)) {
            throw new BusinessException("新密码不能与原密码相同");
        }

        empMapper.updatePassword(id, Md5Util.encode(newPassword));
    }

    @Override
    public List<EmpOptionVO> listOptions(Integer job, Integer category) {
        // 显式传工种时以工种为准；只传报修类型时，按类型反推可能的工种
        List<Integer> jobs = job != null ? Collections.singletonList(job) : jobsOfCategory(category);
        return empMapper.listOptions(jobs);
    }

    /**
     * 报修类型 → 工种。
     * 一个报修类型可能对应多个工种：水电问题既可能电工去、也可能水暖去，所以返回集合。
     * "其他"没有对应的工种，返回空表示不限，此时所有在岗维修工都是候选，只是没有"推荐"标记。
     */
    private List<Integer> jobsOfCategory(Integer category) {
        if (category == null) {
            return Collections.emptyList();
        }
        return switch (category) {
            case 1 -> List.of(1, 2);   // 水电 → 电工、水暖
            case 2 -> List.of(3);      // 门窗 → 木工
            case 3 -> List.of(4);      // 多媒体
            case 4 -> List.of(5);      // 网络
            case 5 -> List.of(6);      // 空调
            default -> Collections.emptyList();   // 其他
        };
    }

    /**
     * 新增与修改共用的字段校验。
     * 会把 username/name/phone/image 去空格，并根据 role 决定 job/deptId 的去留。
     *
     * @param isNew 新增时 role 可缺省为 2；修改时 role 必须显式传，避免漏传把管理员改成维修工
     */
    private void validateFields(Emp emp, boolean isNew) {
        // ---------- 用户名 ----------
        String username = blankToNull(emp.getUsername());
        if (username == null) {
            throw new BusinessException("用户名不能为空");
        }
        if (username.length() < 3 || username.length() > 20) {
            throw new BusinessException("用户名长度必须是 3~20 个字符");
        }
        emp.setUsername(username);

        // ---------- 姓名 ----------
        String name = blankToNull(emp.getName());
        if (name == null) {
            throw new BusinessException("姓名不能为空");
        }
        if (name.length() > 20) {
            throw new BusinessException("姓名最长 20 个字符");
        }
        emp.setName(name);

        // ---------- 性别 ----------
        if (emp.getGender() == null) {
            emp.setGender(1);
        } else if (emp.getGender() != 1 && emp.getGender() != 2) {
            throw new BusinessException("性别只能是 1（男）或 2（女）");
        }

        // ---------- 手机号 ----------
        String phone = blankToNull(emp.getPhone());
        if (phone != null && !phone.matches("^1\\d{10}$")) {
            throw new BusinessException("手机号格式不正确，应为 1 开头的 11 位数字");
        }
        emp.setPhone(phone);

        // ---------- 头像 ----------
        String image = blankToNull(emp.getImage());
        if (image != null && image.length() > 300) {
            throw new BusinessException("头像地址最长 300 个字符");
        }
        emp.setImage(image);

        // ---------- 角色 ----------
        if (emp.getRole() == null) {
            if (isNew) {
                emp.setRole(ROLE_REPAIRMAN);
            } else {
                throw new BusinessException("角色不能为空");
            }
        }
        if (emp.getRole() < 1 || emp.getRole() > 3) {
            throw new BusinessException("角色只能是 1（管理员）、2（维修工）、3（报修人）");
        }

        // ---------- 状态 ----------
        if (emp.getStatus() == null) {
            emp.setStatus(1);
        } else if (emp.getStatus() != 0 && emp.getStatus() != 1) {
            throw new BusinessException("状态只能是 0（停用）或 1（在职）");
        }

        // ---------- 工种与班组：只看角色 ----------
        if (emp.getRole() == ROLE_REPAIRMAN) {
            if (emp.getJob() == null) {
                throw new BusinessException("维修工必须指定工种");
            }
            if (emp.getJob() < 1 || emp.getJob() > 6) {
                throw new BusinessException("工种只能是 1~6");
            }
            if (emp.getDeptId() == null) {
                throw new BusinessException("维修工必须指定所属班组");
            }
            if (deptMapper.getById(emp.getDeptId()) == null) {
                throw new BusinessException("所属班组不存在");
            }
        } else {
            // 管理员和报修人不属于任何工种/班组。这里必须主动置 null，
            // 否则前端把角色从维修工改成管理员时，残留的工种会一起存进去
            emp.setJob(null);
            emp.setDeptId(null);
        }
    }

    private void checkPasswordLength(String password) {
        if (password.length() < 6 || password.length() > 20) {
            throw new BusinessException("密码长度必须是 6~20 个字符");
        }
    }

    /** 去首尾空格，空串转 null */
    private String blankToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
