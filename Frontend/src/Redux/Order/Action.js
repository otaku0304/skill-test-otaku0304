import api from '@/Api/api';
import * as types from './ActionTypes';

// Action Creators
export const payOrder = ({jwt, orderData,amount}) => async (dispatch) => {
  dispatch({ type: types.PAY_ORDER_REQUEST });

  try {
    const response = await api.post('/api/orders/pay', orderData, {
      headers: {
        Authorization: `Bearer ${jwt}`
      },
    });

    dispatch({
      type: types.PAY_ORDER_SUCCESS,
      payload: response.data,
      amount
    });
    console.log("order success",response.data)
  } catch (error) {
    console.log("error",error)
    dispatch({
      type: types.PAY_ORDER_FAILURE,
      error: error.message,
    });
  }
};

export const getOrderById = (jwt, orderId) => async (dispatch) => {
  dispatch({ type: types.GET_ORDER_REQUEST });

  try {
    const response = await api.get(`/api/orders/${orderId}`, {
      headers: {
        Authorization: `Bearer ${jwt}`
      },
    });

    dispatch({
      type: types.GET_ORDER_SUCCESS,
      payload: response.data,
    });
  } catch (error) {
    dispatch({
      type: types.GET_ORDER_FAILURE,
      error: error.message,
    });
  }
};

export const getAllOrdersForUser = ({ jwt, orderType, assetSymbol, status, startDate, endDate, sortBy, sortOrder, page, size }) => async (dispatch) => {
  dispatch({ type: types.GET_ALL_ORDERS_REQUEST });

  try {
    const response = await api.get('/api/orders', {
      headers: {
        Authorization: `Bearer ${jwt}`
      },
      params: {
        order_type: orderType,
        asset_symbol: assetSymbol,
        status,
        start_date: startDate,
        end_date: endDate,
        sortBy,
        sortOrder,
        page,
        size
      },
    });

    dispatch({
      type: types.GET_ALL_ORDERS_SUCCESS,
      payload: response.data,
    });
    console.log("Orders fetched successfully", response.data)
  } catch (error) {
    console.log("Error fetching orders:", error)
    dispatch({
      type: types.GET_ALL_ORDERS_FAILURE,
      error: error.message,
    });
  }
};

export const cancelOrder = ({ jwt, orderId }) => async (dispatch) => {
  dispatch({ type: types.CANCEL_ORDER_REQUEST });

  try {
    const response = await api.put(`/api/orders/${orderId}/cancel`, null, {
      headers: {
        Authorization: `Bearer ${jwt}`
      },
    });

    dispatch({
      type: types.CANCEL_ORDER_SUCCESS,
      payload: response.data,
    });
    console.log("Order cancelled successfully", response.data);
  } catch (error) {
    console.log("Error cancelling order:", error);
    dispatch({
      type: types.CANCEL_ORDER_FAILURE,
      error: error.response?.data?.message || error.message,
    });
  }
};
