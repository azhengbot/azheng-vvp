import React from 'react';
import { Typography } from 'antd';

const { Title } = Typography;

const Catalog: React.FC = () => {
  return (
    <div>
      <Title level={2}>数据目录</Title>
      <p>数据目录功能将在后续任务中实现...</p>
    </div>
  );
};

export default Catalog;