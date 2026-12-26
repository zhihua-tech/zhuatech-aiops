/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.aiops.service;
import cn.zhuatech.aiops.workspace.ExecutionScope;
import cn.zhuatech.aiops.workspace.ProgressLedger;

import cn.zhuatech.aiops.common.BusinessException; import cn.zhuatech.aiops.dto.AiopsDto.*; import cn.zhuatech.aiops.model.*; import cn.zhuatech.aiops.repository.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.*;
/**
 * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
 */
@Service @Transactional(readOnly=true) public class AiopsService {
    private final ExecutionScope scope;
    private final ProgressLedger ledger;
    private final WorkRecordRepository orders; private final ActivityRecordRepository reports; private final ResourceRegisterRepository resources; private final ReviewRecordRepository reviewRecords; private final CurrentUserService current;
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public AiopsService(WorkRecordRepository orders,ActivityRecordRepository reports,ResourceRegisterRepository resources,ReviewRecordRepository reviewRecords,CurrentUserService current, ExecutionScope scope, ProgressLedger ledger) {
    this.scope=scope;
    this.ledger=ledger;
    this.orders=orders;this.reports=reports;this.resources=resources;this.reviewRecords=reviewRecords;this.current=current;}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    @Transactional(readOnly=true) public Dashboard shopfloorDashboard(){
      return dashboard(scope.orders());
    }
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    @Transactional(readOnly=true) public Dashboard adminDashboard(){
      return dashboard(scope.orders());
    }
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    @Transactional(readOnly=true) public List<WorkRecordView> workRecords(){
      return scope.orders().stream().map(this::view).toList();
    }
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    @Transactional public ReportResult report(Long id,ReportRequest request){
      var receipt=ledger.record(id,request.operationName(),request.goodQty(),request.defectQty(),request.remark(),null,null);
      return new ReportResult(receipt.record(),receipt.done(),receipt.issues(),receipt.progress(),receipt.state());
    }
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    private Dashboard dashboard(List<WorkRecord> list){long planned=list.stream().mapToLong(WorkRecord::getPlannedQty).sum(),done=list.stream().mapToLong(WorkRecord::getCompletedQty).sum(),defects=list.stream().mapToLong(WorkRecord::getDefectQty).sum();int rate=planned==0?0:Math.round(done*100f/planned);List<Metric> metrics=List.of(new Metric("关联信号数量",String.format("%,d",planned),list.size()+" 个智能事件","blue"),new Metric("事件处置进度",rate+"%",String.format("%,d / %,d",done,planned),"green"),new Metric("告警收敛率",String.format("%.1f%%",done+defects==0?100d:done*100d/(done+defects)),defects+" 个影响实例","warn"),new Metric("高优事件预警",scope.resources().stream().filter(r -> r.getStatus()==ResourceRegister.Status.ALARM).count()+"",scope.pendingCount()+" 项待审批","red"));return new Dashboard(metrics,list.stream().map(this::view).toList(),scope.resources().stream().map(e->new ControlView(e.getCode(),e.getName(),e.getOperatingUnit().getName(),e.getStatus().name(),e.getOee(),e.getLastHeartbeat())).toList(),scope.reviews().stream().map(i->new ReviewRecordView(i.getReviewRecordNo(),i.getWorkRecord().getRecordNo(),i.getWorkRecord().getSubjectName(),i.getReviewRecordType(),i.getReviewRecordQty(),i.getDefectQty(),i.getResult().name(),i.getInspector())).toList());}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    private WorkRecordView view(WorkRecord o){return new WorkRecordView(o.getId(),o.getRecordNo(),o.getSubjectCode(),o.getSubjectName(),o.getOperatingUnit().getName(),o.getOperatingUnit().getWorkshop(),o.getPlannedQty(),o.getCompletedQty(),o.getDefectQty(),o.getDueDate(),o.getStatus().name(),o.getVersionNo(),progress(o));}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    private int progress(WorkRecord o){return o.getPlannedQty()==0?0:Math.min(100,Math.round(o.getCompletedQty()*100f/o.getPlannedQty()));}
}
