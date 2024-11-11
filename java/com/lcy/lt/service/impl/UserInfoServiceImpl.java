package com.lcy.lt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcy.lt.entity.*;
import com.lcy.lt.entity.http.TeamIncomeInfo;
import com.lcy.lt.mapper.UserInfoMapper;
import com.lcy.lt.service.BanlanceFundRecordService;
import com.lcy.lt.service.SignInService;
import com.lcy.lt.service.TransactionRecordsService;
import com.lcy.lt.service.UserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcy.lt.utils.CalculationUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.lcy.lt.entity.IncomeConstant.FUND_GET_SEEK;
import static com.lcy.lt.entity.IncomeConstant.PRODUCT_REINVESTEMT;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfoEntity> implements UserInfoService {

    @Autowired
    RedissonClient redissonClient;
    @Autowired
    TransactionRecordsService transactionRecordsService;

    @Autowired
    BanlanceFundRecordService banlanceFundRecordService;
    @Autowired
    SignInService signInService;

    public UserInfoEntity getUserWithdrawalBalance(int id) {

        RLock lock = redissonClient.getLock("lock_withdrawal_balance" + id);
        UserInfoEntity userInfoEntity = null;
        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {
                userInfoEntity = baseMapper.selectById(id);


            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
        return userInfoEntity;
    }

    @Override
    public void updateUserIncome(int type, int id, double money) {

        RLock lock = redissonClient.getLock("lock_withdrawal_balance" + id);
        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {

                UserInfoEntity userInfoEntity = baseMapper.selectById(id);
                UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", id);// 设置更新条件，这里是用户ID等于userId


                if (type == IncomeConstant.SIGN) {
                    int signcome = userInfoEntity.getSignInIncome();
                    int lastsigndays = userInfoEntity.getSigninLastsDays();
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));
                    int signcome_new = (int) (signcome + money);

                    updateWrapper.set("sign_in_income", signcome_new);
                    updateWrapper.set("withdrawal_balance", balance_new);

                    List<SignInEntity> slist = signInService.signBeforedays(id, 1);
                    if (slist != null && slist.size() > 0)
                        lastsigndays += 1;
                    else
                        lastsigndays = 1;

                    updateWrapper.set("signin_lasts_days", lastsigndays);

                } else if (type == IncomeConstant.WITHDRAWAL) {//提现时减去

                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double balance_new = CalculationUtils.sub(String.valueOf(balance), String.valueOf(money));

                    updateWrapper.set("withdrawal_balance", balance_new);

                } else if (type == IncomeConstant.WITHDRAWAL_TIMEOUT || type == IncomeConstant.WITHDRAWAL_FAIL) {//提现失败或提现超时恢复

                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));

                    updateWrapper.set("withdrawal_balance", balance_new);

                } else if (type == IncomeConstant.PRODUCT_LICAI) {

                    double teamproductIncome = userInfoEntity.getTeamProductIncome().doubleValue();
                    int licaiIncome = userInfoEntity.getLichaiIncome();
                    int lichaiIncomeDaily = userInfoEntity.getLichaiIncomeDaily();
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double teamproductIncome_new = CalculationUtils.add(String.valueOf(teamproductIncome), String.valueOf(money));
                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));
                    int licaiIncome_new = (int) (licaiIncome + money);
                    int lichaiIncomeDaily_new = (int) (lichaiIncomeDaily + money);

                    updateWrapper.set("team_product_income", teamproductIncome_new);
                    updateWrapper.set("withdrawal_balance", balance_new);
                    updateWrapper.set("lichai_income", licaiIncome_new);
                    updateWrapper.set("lichai_income_daily", lichaiIncomeDaily_new);

                } else if (type == IncomeConstant.PRODUCT_SHARE) {

                    double teamproductIncome = userInfoEntity.getTeamProductIncome().doubleValue();
                    int shareIncome = userInfoEntity.getShareIncome();
                    int shareIncomeDaily = userInfoEntity.getShareIncomeDaily();
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double teamproductIncome_new = CalculationUtils.add(String.valueOf(teamproductIncome), String.valueOf(money));
                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));
                    int shareIncome_new = (int) (shareIncome + money);
                    int shareIncomeDaily_new = (int) (shareIncomeDaily + money);

                    updateWrapper.set("team_product_income", teamproductIncome_new);
                    updateWrapper.set("withdrawal_balance", balance_new);
                    updateWrapper.set("share_income", shareIncome_new);
                    updateWrapper.set("share_income_daily", shareIncomeDaily_new);
                } else if (type == IncomeConstant.PROMOTION) {

                    double productincome = userInfoEntity.getTeamProductIncome().doubleValue();
                    double balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double productincome_new = CalculationUtils.add(String.valueOf(productincome), String.valueOf(money));
                    double balance_new = CalculationUtils.add(String.valueOf(balance), String.valueOf(money));

                    updateWrapper.set("team_product_income", productincome_new);
                    updateWrapper.set("withdrawal_balance", balance_new);

                } else if (type == IncomeConstant.PRODUCT_REINVESTEMT || type == IncomeConstant.PRODUCT_Investment) {
                    //定投和复投的余额支付都在这里处理
                    double fund_balance = userInfoEntity.getFundBalance().doubleValue();

                    double fund_balance_new = CalculationUtils.sub(String.valueOf(fund_balance), String.valueOf(money));

                    updateWrapper.set("fund_balance", fund_balance_new);
                } else if (type == IncomeConstant.PRODUCT_REINVESTEMT) {

                    double fund_balance = userInfoEntity.getFundBalance().doubleValue();

                    double fund_balance_new = CalculationUtils.sub(String.valueOf(fund_balance), String.valueOf(money));

                    updateWrapper.set("fund_balance", fund_balance_new);
                } else if (type == IncomeConstant.WITHDRAWAL_TO_FUND) {

                    double fund_balance = userInfoEntity.getFundBalance().doubleValue();
                    double withdrawal_balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double withdrawal_balance_new = CalculationUtils.sub(String.valueOf(withdrawal_balance), String.valueOf(money));
                    double fund_balance_new = CalculationUtils.add(String.valueOf(fund_balance), String.valueOf(money));

                    updateWrapper.set("withdrawal_balance", withdrawal_balance_new);
                    updateWrapper.set("fund_balance", fund_balance_new);

                    BanlanceFundRecordEntity bfr = new BanlanceFundRecordEntity();
                    bfr.setUserId(id);
                    bfr.setType((byte) 1);
                    bfr.setMoney(BigDecimal.valueOf(money));
                    bfr.setPreFundBalance(BigDecimal.valueOf(fund_balance));
                    bfr.setPreWithdrawalBalance(BigDecimal.valueOf(withdrawal_balance));
                    banlanceFundRecordService.save(bfr);

                } else if (type == IncomeConstant.FUND_TO_WITHDRAWAL) {

                    double fund_balance = userInfoEntity.getFundBalance().doubleValue();
                    double withdrawal_balance = userInfoEntity.getWithdrawalBalance().doubleValue();

                    double withdrawal_balance_new = CalculationUtils.add(String.valueOf(withdrawal_balance), String.valueOf(money));
                    double fund_balance_new = CalculationUtils.sub(String.valueOf(fund_balance), String.valueOf(money));

                    updateWrapper.set("withdrawal_balance", withdrawal_balance_new);
                    updateWrapper.set("fund_balance", fund_balance_new);

                    BanlanceFundRecordEntity bfr = new BanlanceFundRecordEntity();
                    bfr.setUserId(id);
                    bfr.setType((byte) 0);
                    bfr.setMoney(BigDecimal.valueOf(money));
                    bfr.setPreFundBalance(BigDecimal.valueOf(fund_balance));
                    bfr.setPreWithdrawalBalance(BigDecimal.valueOf(withdrawal_balance));
                    banlanceFundRecordService.save(bfr);
                }else if(type == IncomeConstant.FUND_GET_SEEK){

                    double fund_balance = userInfoEntity.getFundBalance().doubleValue();
                    double withdrawal_balance = userInfoEntity.getWithdrawalBalance().doubleValue();
                    double fund_balance_new = CalculationUtils.add(String.valueOf(fund_balance), String.valueOf(money));

                    updateWrapper.set("fund_balance", fund_balance_new);

                    BanlanceFundRecordEntity bfr = new BanlanceFundRecordEntity();
                    bfr.setUserId(id);
                    bfr.setType((byte) 2);
                    bfr.setMoney(BigDecimal.valueOf(money));
                    bfr.setPreFundBalance(BigDecimal.valueOf(fund_balance));
                    bfr.setPreWithdrawalBalance(BigDecimal.valueOf(withdrawal_balance));
                    banlanceFundRecordService.save(bfr);
                }

                baseMapper.update(null, updateWrapper);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void updateFundIncome(int id, int investmentincome, int reinvestmentincome) {
        //这里锁与余额那里保持一致，因为余额与当前处理逻辑有并发关系
        RLock lock = redissonClient.getLock("lock_withdrawal_balance" + id);
        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {

                UserInfoEntity userInfoEntity = baseMapper.selectById(id);

                int fund_investment_income = userInfoEntity.getFundInvestmentIncome();
                int fund_reinvestment_income = userInfoEntity.getFundReinvestmentIncome();

                fund_investment_income += investmentincome;
                fund_reinvestment_income += reinvestmentincome;

                int totalincome = fund_reinvestment_income + fund_investment_income;

                UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", id) // 设置更新条件，这里是用户ID等于userId
                        .set("fund_investment_income_daily", investmentincome)
                        .set("fund_reinvestment_income_daily", reinvestmentincome)
                        .set("fund_investment_income", fund_investment_income)
                        .set("fund_reinvestment_income", fund_reinvestment_income)
                        .set("fund_balance", totalincome);
                baseMapper.update(null, updateWrapper);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void updateUserFudaiIncome(int id, int money) {

        RLock lock = redissonClient.getLock("lock_fudai_income" + id);
        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {
                UserInfoEntity userInfoEntity = baseMapper.selectById(id);
                int accumulate = userInfoEntity.getFudaiIncome();
                int increaseDaily = userInfoEntity.getFudaiIncomeDaily();
                increaseDaily += money;
                accumulate += money;
                UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", id) // 设置更新条件，这里是用户ID等于userId
                        .set("fudai_income", accumulate)
                        .set("fudai_income_daily", increaseDaily);
                baseMapper.update(null, updateWrapper);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }
//    invatetion_active_count

    @Override
    public void updateUserFudaiActiveCount(int id, int count) {
        /**
         * 只会在单线程队列中调用，因此不需要上锁
         */

        UserInfoEntity userInfoEntity = baseMapper.selectById(id);
        int activeCount = userInfoEntity.getInvatetionActiveCount();
        activeCount += count;
        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("invatetion_active_count", activeCount);
        if (activeCount == 50)
            updateWrapper.set("member_level", "铜牌团长");
        else if (activeCount == 200)
            updateWrapper.set("member_level", "银牌团长");
        else if (activeCount == 800)
            updateWrapper.set("member_level", "金牌团长");
        else if (activeCount == 3000)
            updateWrapper.set("member_level", "尊耀团长");
        baseMapper.update(null, updateWrapper);

    }

    @Override
    public void updateUserShareCount(int id, int count) {
        /**
         * 只会在单线程队列中调用，因此不需要上锁
         */

        UserInfoEntity userInfoEntity = baseMapper.selectById(id);
        int sharecount = userInfoEntity.getShareCount();
        sharecount += count;
        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("share_count", sharecount);
        baseMapper.update(null, updateWrapper);

    }

    @Override
    public void updateUserLicaiCount(int id, int count) {
        /**
         * 只会在单线程队列中调用，因此不需要上锁
         */

        UserInfoEntity userInfoEntity = baseMapper.selectById(id);
        int licaicount = userInfoEntity.getLichaiCount();
        licaicount += count;
        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("lichai_count", licaicount);
        baseMapper.update(null, updateWrapper);

    }

    @Override
    public void updateUserFundInvestmentCount(int id, int count) {
        /**
         * 只会在单线程队列中调用，因此不需要上锁
         */

        UserInfoEntity userInfoEntity = baseMapper.selectById(id);
        int fundInvestmentCount = userInfoEntity.getFundInvestmentCount();
        fundInvestmentCount += count;
        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("fund_investment_count", fundInvestmentCount);
        baseMapper.update(null, updateWrapper);

    }

    @Override
    public void updateUserFundReinvestmentCount(int id, int count) {
        /**
         * 只会在单线程队列中调用，因此不需要上锁
         */
        UserInfoEntity userInfoEntity = baseMapper.selectById(id);
        int fundreinvestmentCount = userInfoEntity.getFundReinvestmentCount();
        fundreinvestmentCount += count;
        UpdateWrapper<UserInfoEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .set("fund_reinvestment_count", fundreinvestmentCount);
        baseMapper.update(null, updateWrapper);

    }

    @Override
    public TeamIncomeInfo team(int userid) {

        List<UserInfoEntity> allUser = list();
        List<TransactionRecordsEntity> allTr = transactionRecordsService.list();

        UserInfoEntity self = allUser.stream().filter(item -> item.getId().intValue() == userid).findFirst().orElse(null);

        TeamIncomeInfo teamIncomeInfo = new TeamIncomeInfo();
        teamIncomeInfo.setUserId(userid);
        teamIncomeInfo.setPhone(self.getPhone());
        teamIncomeInfo.setName(self.getName());
        teamIncomeInfo.setLevel1(new ArrayList<>());
        teamIncomeInfo.setLevel2(new ArrayList<>());
        teamIncomeInfo.setLevel3(new ArrayList<>());

        updateTeamLevelIncomeInfo(teamIncomeInfo, 1, teamIncomeInfo, allUser, allTr);

        return teamIncomeInfo;
    }

    void updateTeamLevelIncomeInfo(TeamIncomeInfo top, Integer level, TeamIncomeInfo self,
                                   List<UserInfoEntity> allUser, List<TransactionRecordsEntity> trList) {


        if (level > 3)
            return;


        //统计自己的推广收益
        calculateSelfIncome(self, trList);

        //查找子用户
        allUser.stream().filter(tu -> (tu.getParentId() != null && (tu.getParentId().intValue() == self.getUserId())))
                .forEach(user -> {

                    LocalDate today = LocalDate.now();
                    LocalDate usrCreateDate = user.getCreateTime().toLocalDate();

                    //邀请人数+1
                    self.setInvitationCount(self.getInvitationCount() + 1);
                    if (usrCreateDate.equals(today))
                        self.setIncreaseToday(self.getIncreaseToday() + 1);

                    TeamIncomeInfo ti = new TeamIncomeInfo();
                    ti.setUserId(user.getId());
                    ti.setName(user.getName());
                    ti.setPhone(user.getPhone());
                    ti.setMemberLevel(user.getMemberLevel());

                    if (level == 1)
                        top.getLevel1().add(ti);
                    else if (level == 2)
                        top.getLevel2().add(ti);
                    else if (level == 3)
                        top.getLevel3().add(ti);
                    updateTeamLevelIncomeInfo(top, level + 1, ti, allUser, trList);
//                    }
                });

    }


    void calculateSelfIncome(TeamIncomeInfo ti, List<TransactionRecordsEntity> trList) {


        LocalDate today = LocalDate.now();


        trList.stream().filter(
                item -> (item.getLevel1UserId() != null && item.getLevel1UserId().intValue() == ti.getUserId().intValue())
                        || (item.getLevel2UserId() != null && item.getLevel2UserId().intValue() == ti.getUserId().intValue())
                        || (item.getLevel3UserId() != null && item.getLevel3UserId().intValue() == ti.getUserId().intValue())
                        || (item.getTeam1UsrId() != null && item.getTeam1UsrId().intValue() == ti.getUserId().intValue())
                        || (item.getTeam2UsrId() != null && item.getTeam2UsrId().intValue() == ti.getUserId().intValue())
                        || (item.getTeam3UsrId() != null && item.getTeam3UsrId().intValue() == ti.getUserId().intValue())
                        || (item.getTeam4UsrId() != null && item.getTeam4UsrId().intValue() == ti.getUserId().intValue())
        ).forEach(transaction -> {


            LocalDate trDate = transaction.getCreateTime().toLocalDate();
            //订单数量
            ti.setOrderCount(ti.getOrderCount() + 1);
            ti.setIncomeTime(transaction.getCreateTime().toLocalDate());

            BigDecimal level1Income = BigDecimal.valueOf(0);
            BigDecimal level2Income = BigDecimal.valueOf(0);
            BigDecimal level3Income = BigDecimal.valueOf(0);
            BigDecimal team1Income = BigDecimal.valueOf(0);
            BigDecimal team2Income = BigDecimal.valueOf(0);
            BigDecimal team3Income = BigDecimal.valueOf(0);
            BigDecimal team4Income = BigDecimal.valueOf(0);

            if (transaction.getLevel1UserId() != null && transaction.getLevel1UserId().intValue() == ti.getUserId().intValue())
                level1Income = transaction.getLevel1Income();
            if (transaction.getLevel2UserId() != null && transaction.getLevel2UserId().intValue() == ti.getUserId().intValue())
                level2Income = transaction.getLevel2Income();
            if (transaction.getLevel3UserId() != null && transaction.getLevel3UserId().intValue() == ti.getUserId().intValue())
                level3Income = transaction.getLevel3Income();
            if (transaction.getTeam1UsrId() != null && transaction.getTeam1UsrId().intValue() == ti.getUserId().intValue())
                team1Income = transaction.getTeam1Income();
            if (transaction.getTeam2UsrId() != null && transaction.getTeam2UsrId().intValue() == ti.getUserId().intValue())
                team2Income = transaction.getTeam2Income();
            if (transaction.getTeam3UsrId() != null && transaction.getTeam3UsrId().intValue() == ti.getUserId().intValue())
                team3Income = transaction.getTeam3Income();
            if (transaction.getTeam4UsrId() != null && transaction.getTeam4UsrId().intValue() == ti.getUserId().intValue())
                team4Income = transaction.getTeam4Income();

            BigDecimal newIncrease = BigDecimal.valueOf(0);

            newIncrease = newIncrease.add(level1Income).add(level2Income).add(level3Income)
                    .add(team1Income).add(team2Income).add(team3Income).add(team4Income);

            ti.setKickback(ti.getKickback().add(newIncrease));

            if (trDate.equals(today) && transaction.getTransactionMoney() != null) {
                ti.setIncomeToday(ti.getIncomeToday().add(transaction.getTransactionMoney()));
            }
        });

    }
}
