import apiClient from '../api/axiosConfig';

const API_URL = '/v1/users';

const changePassword = (passwordData) => {
  return apiClient.patch(`${API_URL}/change-password`, passwordData);
};

const exportMyData = () => {
  return apiClient.get(`${API_URL}/me/export`);
};

const deleteMyAccount = () => {
  return apiClient.delete(`${API_URL}/me`);
};

const userService = {
  changePassword,
  exportMyData,
  deleteMyAccount,
};

export default userService;
