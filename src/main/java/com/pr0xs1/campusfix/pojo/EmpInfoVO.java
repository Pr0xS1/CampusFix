package com.pr0xs1.campusfix.pojo;

import lombok.Data;

/**
 * 当前登录用户的身份信息（GET /auth/me）
 * <p>
 * 字段就是前端要放进 localStorage 的那几项：名字显示在右上角、role 决定菜单和按钮权限、
 * deptName 显示在个人信息区。登录接口（POST /auth/login）在它的基础上多一个 token，
 * 所以另一个类 LoginVO 继承它。
 * <p>
 * 为什么不直接返回 Emp 实体：Emp 里有 password，加了 @JsonIgnore 也只是挡住当前字段，
 * 以后 Emp 再加 idCard、salt 之类的字段，每加一个都得记着补注解，漏一个就是事故。
 * 这里压根没这个字段，从结构上就不可能漏。
 * <p>
 * 也不含 gender / job / entrydate / phone：登录只要够渲染顶栏和菜单即可，
 * 员工档案归「维修工详情 GET /emps/{id}」管，那边用 EmpDetailVO。
 */
@Data
public class EmpInfoVO {

    /**
     * 主键，转成数字返回
     * <p>
     * 接口文档这里写的是 "id": "1"（字符串），我改成了数字。emp.id 是 int unsigned，
     * 最大值 42 亿，远不到 JS 的 2^53 安全上限，没有转字符串的必要——
     * repair_order.id 那种 BIGINT 才需要转，它已经单独在 OrderVO 里声明成 String 了。
     * <p>
     * 关键在于类型要和别的接口对齐：列表接口 EmpVO.id、详情 EmpDetailVO.id 都是数字，
     * 如果只有登录返回字符串，前端写 user.id === row.creatorId 会因为类型不同恒为 false，
     * 比如"不能删自己"的前端拦截就会失效（后端仍然拦得住，但提示体验就没了）。
     * 真要按文档给字符串，只需把这个字段改成 String，Service 里 String.valueOf 一下。
     */
    private Integer id;

    /** 登录用户名 */
    private String username;

    /** 真实姓名，顶栏显示这个而不是 username */
    private String name;

    /** 头像相对路径，没上传过就是 null，前端给个默认头像 */
    private String image;

    /** 角色：1 管理员　2 维修工　3 报修人；前端据此决定菜单和按钮 */
    private Integer role;

    /** 所属班组，管理员和报修人为 null */
    private Integer deptId;

    /** 班组名，联 dept 取出；管理员和报修人为 null */
    private String deptName;
}
