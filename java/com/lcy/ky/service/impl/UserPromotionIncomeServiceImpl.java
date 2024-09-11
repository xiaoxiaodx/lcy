package com.lcy.ky.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.entity.UserPromotionIncomeEntity;
import com.lcy.ky.entity.http.TeamIncomeInfo;
import com.lcy.ky.mapper.UserPromotionIncomeMapper;
import com.lcy.ky.service.UserInfoService;
import com.lcy.ky.service.UserPromotionIncomeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-17
 */
@Service
public class UserPromotionIncomeServiceImpl extends ServiceImpl<UserPromotionIncomeMapper, UserPromotionIncomeEntity> implements UserPromotionIncomeService {


    @Autowired
    UserPromotionIncomeMapper mapper;

    @Autowired
    UserInfoService userInfoService;

    @Override
    public int batchInsert(List<UserPromotionIncomeEntity> list) {
        return mapper.batchInsert(list);
    }


    public TeamIncomeInfo team(Integer userid) {


        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", userid);
        UserInfoEntity self = userInfoService.getOne(queryWrapper);


        TeamIncomeInfo teamIncomeInfo = new TeamIncomeInfo();
        teamIncomeInfo.setUserId(userid);
        teamIncomeInfo.setPhone(self.getPhone());
        teamIncomeInfo.setName(self.getName());


        List<Integer> incomeUserIds = new ArrayList<>();
        List<UserInfoEntity> incomeUsers = new ArrayList<>();

        //一级用户及 id
        queryWrapper = new QueryWrapper();
        queryWrapper.eq("parent_id", self.getId());
        List<UserInfoEntity> userList1 = userInfoService.list(queryWrapper);
        List<Integer> ids1 = userList1.stream().map(UserInfoEntity::getId).collect(Collectors.toList());

        if (userList1 != null && userList1.size() > 0) {
            incomeUserIds.addAll(ids1);
            incomeUsers.addAll(userList1);
            //二级用户
            List<UserInfoEntity> userList2 = userInfoService.batchSelectByParenId(ids1);
            List<Integer> ids2 = userList2.stream().map(UserInfoEntity::getId).collect(Collectors.toList());

            if (userList2 != null && userList2.size() > 0) {
                incomeUserIds.addAll(ids2);
                incomeUsers.addAll(userList2);
                //三级用户
                List<UserInfoEntity> userList3 = userInfoService.batchSelectByParenId(ids2);
                List<Integer> ids3 = userList3.stream().map(UserInfoEntity::getId).collect(Collectors.toList());
                if (userList3 != null && userList3.size() > 0) {

                    incomeUserIds.addAll(ids3);
                    incomeUsers.addAll(userList3);

                }
            }

        }

        List<UserPromotionIncomeEntity> promotionEntities = new ArrayList<>();
        if (incomeUserIds.size() > 0)
            promotionEntities = mapper.batchSelectByIncomeUserid(incomeUserIds);

        teamIncomeInfo.setLevl1(new ArrayList<>());
        teamIncomeInfo.setLevl2(new ArrayList<>());
        teamIncomeInfo.setLevl3(new ArrayList<>());

        //更新顶级
        QueryWrapper queryWrapper1 = new QueryWrapper();
        queryWrapper1.eq("income_user_id",teamIncomeInfo.getUserId().intValue());
        List<UserPromotionIncomeEntity> topPromotionEntities = mapper.selectList(queryWrapper1);
        topPromotionEntities.forEach(
                promotionIncome -> {

                    //团队管理奖励
                    BigDecimal cr = promotionIncome.getAchievenmentReward() == null ? BigDecimal.valueOf(0) : promotionIncome.getAchievenmentReward();
                    teamIncomeInfo.setAchievenmentReward(teamIncomeInfo.getAchievenmentReward().add(cr));
                    //团队收益
                    BigDecimal pr = promotionIncome.getPromotionReward() == null ? BigDecimal.valueOf(0) : promotionIncome.getPromotionReward();
                    teamIncomeInfo.setPromotionReward(teamIncomeInfo.getPromotionReward()
                            .add(pr));
                    //订单数量
                    teamIncomeInfo.setOrderCount(teamIncomeInfo.getOrderCount() + 1);
                    teamIncomeInfo.setIncomeTime(promotionIncome.getCreateTime().toLocalDate());


                });

        updateTeamLevelIncomeInfo(teamIncomeInfo, 1, teamIncomeInfo, incomeUsers, promotionEntities);


        return teamIncomeInfo;
    }


    void updateTeamLevelIncomeInfo(TeamIncomeInfo top, Integer level, TeamIncomeInfo parent,
                                   List<UserInfoEntity> allUser, List<UserPromotionIncomeEntity> promotionEntities) {


        if (level > 3)
            return;
        //
        allUser.stream().filter(tu -> (tu.getParentId() != null && (tu.getParentId().intValue() == parent.getUserId())))
                .forEach(user -> {
                    //邀请人数+1
                    parent.setInvitationCount(parent.getInvitationCount() + 1);
                    TeamIncomeInfo ti = new TeamIncomeInfo();
                    ti.setUserId(user.getId());
                    ti.setName(user.getName());
                    ti.setPhone(user.getPhone());

                    //统计收益用户的总和
                    promotionEntities.stream().filter(item -> item.getIncomeUserId().intValue() == user.getId().intValue()).forEach(
                            promotionIncome -> {

                                //团队管理奖励
                                BigDecimal cr = promotionIncome.getAchievenmentReward() == null ? BigDecimal.valueOf(0) : promotionIncome.getAchievenmentReward();
                                ti.setAchievenmentReward(ti.getAchievenmentReward().add(cr));
                                //团队收益
                                BigDecimal pr = promotionIncome.getPromotionReward() == null ? BigDecimal.valueOf(0) : promotionIncome.getPromotionReward();
                                ti.setPromotionReward(ti.getPromotionReward()
                                        .add(pr));

                                //订单数量
                                ti.setOrderCount(ti.getOrderCount() + 1);
                                ti.setIncomeTime(promotionIncome.getCreateTime().toLocalDate());

                            });

//                    if(ti.getPromotionReward().doubleValue()>0) {
                    if (level == 1)
                        top.getLevl1().add(ti);
                    else if (level == 2)
                        top.getLevl2().add(ti);
                    else if (level == 3)
                        top.getLevl3().add(ti);
//                    }
                    updateTeamLevelIncomeInfo(top, level + 1, ti, allUser, promotionEntities);

                });

    }

}
