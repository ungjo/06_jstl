package member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// MemberDAO : DB의 member테이블에서 접근해서 
// 데이터를 DTO단위로 넣거나 빼오는 역할을 담당
public class MemberDAO {

//	1. 회원등록(insert)
//	MemberDTO(회원 한명의 정보)를 전달받아, DB에 저장
	public void insertMember(MemberDTO dto) {
		int result = 0; // 실행 결과를 담을 변수(성공한 행의 개수)

//		sql문 작성
		String sql = "insert into member(member_name, member_age, member_pwd) values(?, ?, ?)";

		Connection conn = null;
		PreparedStatement pstmt = null;

		try {
//			1단계 : 연결 통로
			conn = DBConnection.getConnection();
//			2단계 : SQL 구조 객체 생성
			pstmt = conn.prepareStatement(sql);

//			3단계 : ?(위치 홀더)에 실제 데이터 채우기
			pstmt.setString(1, dto.getMemberName());
			pstmt.setInt(2, dto.getMemberAge());
			pstmt.setString(3, dto.getMemberPwd());

//			4단계 : SQL실행 (insert이므로 executeUpdate 사용)
			result = pstmt.executeUpdate();

//			5단계 : 결과 확인
			if (result > 0) {
				System.out.println("회원 등록 완료!");
			} else {
				System.out.println("회원 등록 실패!");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
//			6단계 : 자원 해제 
			try {
				if (pstmt != null) {
					pstmt.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (conn != null) {
					conn.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

		}

	} // insertMember

//	2. 전체 회원 조회(select all)
//	DB에 있는 모든 회원 정보를 List에 담아서 반환
	public List<MemberDTO> selectAll() {

		List<MemberDTO> list = new ArrayList<>(); // 회원 정보들을 저장할 리스트
		String sql = "select * from member order by member_id";

		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			conn = DBConnection.getConnection();
			pstmt = conn.prepareStatement(sql);
//			select이므로 executeQuery()를 사용하여 결과 집합(ResultSet)을 받습니다
			rs = pstmt.executeQuery();

//			데이터가 있는 만큼 반복해서 한줄씩 읽는다
			while (rs.next()) {
//				현재 줄에서 데이터 추출
				int id = rs.getInt("member_id");
				String name = rs.getString("member_name");
				int age = rs.getInt("member_age");
				String pwd = rs.getString("member_pwd");

//				읽어온 데이터로 DTO객체 생성
				MemberDTO dto = new MemberDTO(id, name, age, pwd);

//				바구니(List)에 한명씩 추가
				list.add(dto);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
//			자원해제 - 역순으로 닫기
			try {
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (pstmt != null) {
					pstmt.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (conn != null) {
					conn.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return list; // MemberDTO객체들이 저장된 List 반환
	} // selectAll()

//	3. 회원수정(update)
//	MemberDTO를 전달받아, 해당 MEMBER_ID의 이름과 나이를 변경
	public void updateMember(MemberDTO dto) {
//		update문 : where 조건(member_id)으로 수정할 행을 찾고, 
//				set로 바꿀 값을 지정
		String sql = "update member set member_name = ?, " + "member_age = ? where member_id = ?";

		Connection conn = null;
		PreparedStatement pstmt = null;

		try {
			conn = DBConnection.getConnection();
			pstmt = conn.prepareStatement(sql);

//			?(위치 홀더)에 값 채우기 
			pstmt.setString(1, dto.getMemberName()); // 첫번째 ? : 새로운 이름
			pstmt.setInt(2, dto.getMemberAge()); // 두번째 ? : 새로운 나이
			pstmt.setInt(3, dto.getMemberId()); // 세번째 ? : 수정할 회원의 ID

			int result = pstmt.executeUpdate();

			if (result > 0) {
				System.out.println("회원 수정 완료!");
			} else {
//				where 조건에 맞는 행이 없을때(존재하지 않는 ID를 입력한 경우)
				System.out.println("해당 회원을 찾을 수 없습니다.");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
//			자원 해제
			try {
				if (pstmt != null) {
					pstmt.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (conn != null) {
					conn.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	} // updateMember

//	4. 회원삭제(delete)
//	삭제할 회원의 member_id를 받아서 해당 행을 DB에서 제거
	public void deleteMember(int memberId) {
//		delete문 : where 조건에 맞는 행을 삭제(조건을 빠트리면 전체 삭제됨 주의!)
		String sql = "delete from member where member_id = ?";

		Connection conn = null;
		PreparedStatement pstmt = null;

		try {
			conn = DBConnection.getConnection();
			pstmt = conn.prepareStatement(sql);

			pstmt.setInt(1, memberId); // ? : 삭제할 회원 아이디

			int result = pstmt.executeUpdate();

			if (result > 0) {
				System.out.println("회원 삭제 완료!");
			} else {
				System.out.println("해당 회원을 찾을 수 없습니다.");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				if (pstmt != null) {
					pstmt.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (conn != null) {
					conn.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

	} // deleteMember

//	5. member_id로 회원 한명을 조회하는 메소드
//	조회 결과가 있으면 MemberDTO를 반환하고, 없으면 null을 반환
	public MemberDTO selectOne(int memberId) {

		String sql = "select * from member where member_id = ?";

		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		MemberDTO dto = null; // 결과를 담을 변수(조회 실패시 null 반환)

		try {
			conn = DBConnection.getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, memberId); // ?에 입력받은 ID를 채운다

			rs = pstmt.executeQuery();

//			rs.next()가 true라면 해당 ID의 회원이 존재한다는 뜻
			if (rs.next()) {
				int id = rs.getInt("member_id");
				String name = rs.getString("member_name");
				int age = rs.getInt("member_age");
				String pwd = rs.getString("member_pwd");

				dto = new MemberDTO(id, name, age, pwd); // 조회한 데이터로 DTO생성
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (pstmt != null) {
					pstmt.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (conn != null) {
					conn.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return dto;
	} // selectOne()

//	6) 로그인 - 이름 + 비밀번호가 일치하는 회원 조회(로그인 인증)
//	반환값 : 일치하는 회원이 있다면 MemberDTO, 없으면 null
	public MemberDTO login(String memberName, String memberPwd) {

		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		MemberDTO dto = null; // 회원을 찾지 못하면 null이 그대로 반환

		try {
			conn = DBConnection.getConnection();

			String sql = "SELECT * FROM MEMBER WHERE MEMBER_NAME = ? AND MEMBER_PWD = ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, memberName); // 첫번째 ? => 이름
			pstmt.setString(2, memberPwd); // 두번째 ? => 비밀번호

			rs = pstmt.executeQuery();

			if (rs.next()) {
				dto = new MemberDTO();
				dto.setMemberId(rs.getInt("member_id"));
				dto.setMemberName(rs.getString("member_name"));
				dto.setMemberAge(rs.getInt("member_age"));
				dto.setMemberPwd(rs.getString("member_pwd"));
			}
			// rs.next()가 false면 dto는 null인 채로 반환 => 로그인 실패

		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (pstmt != null) {
					pstmt.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (conn != null) {
					conn.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

		}
		return dto;
	} // login()

}
