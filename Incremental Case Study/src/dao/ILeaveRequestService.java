package dao;

import entity.LeaveRequest;
import exception.EmployeeNotFoundException;
import exception.InsufficientLeaveBalanceException;
import exception.InvalidLeaveRequestException;
import exception.UnauthorizedApprovalException;
import java.util.List;

public interface ILeaveRequestService {
    LeaveRequest getLeaveRequestById(int leaveRequestId);

    List<LeaveRequest> getAllLeaveRequests();

    boolean addLeaveRequest(LeaveRequest leaveRequest)
            throws InvalidLeaveRequestException, InsufficientLeaveBalanceException, EmployeeNotFoundException;

    boolean updateLeaveRequest(LeaveRequest leaveRequest) throws InvalidLeaveRequestException;

    boolean deleteLeaveRequest(int leaveRequestId);

    LeaveRequest requestLeave(LeaveRequest leaveRequest)
            throws InvalidLeaveRequestException, InsufficientLeaveBalanceException, EmployeeNotFoundException;

    boolean approveLeave(int leaveRequestId, int approverId)
            throws UnauthorizedApprovalException, InvalidLeaveRequestException, EmployeeNotFoundException;

    boolean rejectLeave(int leaveRequestId, int approverId)
            throws UnauthorizedApprovalException, InvalidLeaveRequestException, EmployeeNotFoundException;

    int getRemainingLeaveBalance(int employeeId, String leaveType) throws EmployeeNotFoundException;
}
