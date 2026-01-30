import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { ScrollArea } from "@/components/ui/scroll-area";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Button } from "@/components/ui/button";
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { Avatar, AvatarImage } from "@/components/ui/avatar";
import { getAllOrdersForUser, cancelOrder } from "@/Redux/Order/Action";
import { readableDate } from "@/Util/readableDate";
import { Input } from "@/components/ui/input";
import { 
  Dialog, 
  DialogContent, 
  DialogDescription, 
  DialogFooter, 
  DialogHeader, 
  DialogTitle, 
  DialogTrigger 
} from "@/components/ui/dialog";
import { Loader2 } from "lucide-react";

const TreadingHistory = () => {
  const dispatch = useDispatch();
  const { order } = useSelector((store) => store);
  const [filters, setFilters] = useState({
    orderType: "",
    status: "",
    assetSymbol: "",
    startDate: "",
    endDate: "",
    sortBy: "timestamp",
    sortOrder: "DESC",
    page: 0,
    size: 10
  });

  const [orderToCancel, setOrderToCancel] = useState(null);

  const fetchOrders = () => {
    dispatch(getAllOrdersForUser({ 
      jwt: localStorage.getItem("jwt"),
      ...filters
    }));
  };

  useEffect(() => {
    fetchOrders();
  }, [filters]);

  const handleFilterChange = (key, value) => {
    setFilters(prev => ({ ...prev, [key]: value, page: 0 }));
  };

  const handleCancelOrder = () => {
    if (orderToCancel) {
      dispatch(cancelOrder({
        jwt: localStorage.getItem("jwt"),
        orderId: orderToCancel.id
      })).then(() => {
        fetchOrders();
        setOrderToCancel(null);
      });
    }
  };

  return (
    <div className="space-y-5">
      {/* Filter Section */}
      <div className="flex flex-wrap gap-4 items-end bg-secondary/20 p-4 rounded-lg">
        <div className="space-y-1">
          <p className="text-xs font-semibold uppercase">Order Type</p>
          <Select onValueChange={(v) => handleFilterChange("orderType", v === "ALL" ? "" : v)}>
            <SelectTrigger className="w-[140px]">
              <SelectValue placeholder="All Types" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All Types</SelectItem>
              <SelectItem value="BUY">BUY</SelectItem>
              <SelectItem value="SELL">SELL</SelectItem>
            </SelectContent>
          </Select>
        </div>

        <div className="space-y-1">
          <p className="text-xs font-semibold uppercase">Status</p>
          <Select onValueChange={(v) => handleFilterChange("status", v === "ALL" ? "" : v)}>
            <SelectTrigger className="w-[140px]">
              <SelectValue placeholder="All Status" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All Status</SelectItem>
              <SelectItem value="PENDING">PENDING</SelectItem>
              <SelectItem value="SUCCESS">SUCCESS</SelectItem>
              <SelectItem value="CANCELLED">CANCELLED</SelectItem>
            </SelectContent>
          </Select>
        </div>

        <div className="space-y-1">
          <p className="text-xs font-semibold uppercase">Start Date</p>
          <Input 
            type="date" 
            className="w-[160px]" 
            onChange={(e) => handleFilterChange("startDate", e.target.value)}
          />
        </div>

        <div className="space-y-1">
          <p className="text-xs font-semibold uppercase">Sort By</p>
          <Select defaultValue="timestamp" onValueChange={(v) => handleFilterChange("sortBy", v)}>
            <SelectTrigger className="w-[140px]">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="timestamp">Date</SelectItem>
              <SelectItem value="price">Price</SelectItem>
            </SelectContent>
          </Select>
        </div>

        <Button variant="outline" onClick={() => setFilters({
          orderType: "", status: "", assetSymbol: "", startDate: "", endDate: "", 
          sortBy: "timestamp", sortOrder: "DESC", page: 0, size: 10
        })}>
          Reset
        </Button>
      </div>

      {order.loading ? (
        <div className="flex justify-center py-20">
          <Loader2 className="h-8 w-8 animate-spin" />
        </div>
      ) : (
        <div className="border rounded-md">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Date & Time</TableHead>
                <TableHead>Trading Pair</TableHead>
                <TableHead>Price</TableHead>
                <TableHead>Type</TableHead>
                <TableHead>Status</TableHead>
                <TableHead className="text-right">Action</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {order.orders?.content?.map((item) => (
                <TableRow key={item.id}>
                  <TableCell>
                    <p className="font-medium">{readableDate(item.timestamp).date}</p>
                    <p className="text-xs text-muted-foreground">{readableDate(item.timestamp).time}</p>
                  </TableCell>
                  <TableCell className="flex items-center gap-2">
                    <Avatar className="h-8 w-8">
                      <AvatarImage src={item.orderItem.coin.image} />
                    </Avatar>
                    <span className="font-medium">{item.orderItem.coin.symbol.toUpperCase()}</span>
                  </TableCell>
                  <TableCell>${item.price}</TableCell>
                  <TableCell>
                    <span className={`px-2 py-1 rounded text-xs font-bold ${item.orderType === 'BUY' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                      {item.orderType}
                    </span>
                  </TableCell>
                  <TableCell>
                    <span className={`text-xs font-medium ${item.status === 'SUCCESS' ? 'text-green-600' : item.status === 'CANCELLED' ? 'text-gray-400' : 'text-yellow-600'}`}>
                      {item.status}
                    </span>
                  </TableCell>
                  <TableCell className="text-right">
                    {item.status === 'PENDING' && (
                      <Dialog>
                        <DialogTrigger asChild>
                          <Button variant="ghost" size="sm" className="text-red-500 hover:text-red-700 hover:bg-red-50" onClick={() => setOrderToCancel(item)}>
                            Cancel
                          </Button>
                        </DialogTrigger>
                        <DialogContent>
                          <DialogHeader>
                            <DialogTitle>Cancel Order</DialogTitle>
                            <DialogDescription>
                              Are you sure you want to cancel this {item.orderType} order for {item.orderItem.coin.name}? 
                              {item.orderType === 'BUY' && " The funds will be refunded to your wallet."}
                            </DialogDescription>
                          </DialogHeader>
                          <DialogFooter>
                            <Button variant="outline" onClick={() => setOrderToCancel(null)}>Keep Order</Button>
                            <Button variant="destructive" onClick={handleCancelOrder}>Confirm Cancellation</Button>
                          </DialogFooter>
                        </DialogContent>
                      </Dialog>
                    )}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
          
          {(!order.orders?.content || order.orders.content.length === 0) && (
            <div className="text-center py-10 text-muted-foreground">
              No orders found matching the criteria.
            </div>
          )}

          {/* Pagination */}
          <div className="flex items-center justify-between p-4 border-t">
            <p className="text-sm text-muted-foreground">
              Page {filters.page + 1} of {order.orders?.totalPages || 1}
            </p>
            <div className="flex gap-2">
              <Button 
                variant="outline" 
                size="sm" 
                disabled={filters.page === 0}
                onClick={() => handleFilterChange("page", filters.page - 1)}
              >
                Previous
              </Button>
              <Button 
                variant="outline" 
                size="sm" 
                disabled={filters.page >= (order.orders?.totalPages - 1)}
                onClick={() => handleFilterChange("page", filters.page + 1)}
              >
                Next
              </Button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TreadingHistory;
